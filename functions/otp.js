const functions = require("firebase-functions");
const admin = require("firebase-admin");
const nodemailer = require("nodemailer");
const crypto = require("crypto");

if (!admin.apps.length) admin.initializeApp();
const db = admin.firestore();

const OTP_EXPIRY_MINUTES = 10;
const MAX_VERIFY_ATTEMPTS = 5;
const RESEND_COOLDOWN_SECONDS = 60;

// Gmail sender — must match the Gmail account whose App Password is stored
const SENDER_EMAIL = "vangasamniranjanreddy@gmail.com";
const SENDER_NAME = "LocalBoost";

function hashCode(code) {
  return crypto.createHash("sha256").update(code).digest("hex");
}

function generateCode() {
  return String(crypto.randomInt(0, 1000000)).padStart(6, "0");
}

function createTransporter(appPassword) {
  return nodemailer.createTransporter({
    service: "gmail",
    auth: {
      user: SENDER_EMAIL,
      pass: appPassword, // Gmail App Password (16 chars, no spaces)
    },
  });
}

exports.sendOtpEmail = functions
  .runWith({ secrets: ["GMAIL_APP_PASSWORD"] })
  .https.onCall(async (data, context) => {
    const email = (data.email || "").trim().toLowerCase();

    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "A valid email address is required."
      );
    }

    const docRef = db.collection("otp_verifications").doc(email);
    const existing = await docRef.get();

    if (existing.exists) {
      const lastSentAt = existing.data().createdAt?.toDate?.() ?? new Date(0);
      const secondsSinceLastSend = (Date.now() - lastSentAt.getTime()) / 1000;
      if (secondsSinceLastSend < RESEND_COOLDOWN_SECONDS) {
        throw new functions.https.HttpsError(
          "resource-exhausted",
          `Please wait ${Math.ceil(RESEND_COOLDOWN_SECONDS - secondsSinceLastSend)}s before requesting another code.`
        );
      }
    }

    const code = generateCode();
    const codeHash = hashCode(code);
    const expiresAt = new Date(Date.now() + OTP_EXPIRY_MINUTES * 60 * 1000);

    await docRef.set({
      codeHash,
      expiresAt: admin.firestore.Timestamp.fromDate(expiresAt),
      attempts: 0,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      verified: false,
    });

    const transporter = createTransporter(process.env.GMAIL_APP_PASSWORD);

    const mailOptions = {
      from: `"${SENDER_NAME}" <${SENDER_EMAIL}>`,
      to: email,
      subject: "Your LocalBoost verification code",
      text: `Your LocalBoost verification code is: ${code}\n\nThis code expires in ${OTP_EXPIRY_MINUTES} minutes.\n\nIf you didn't request this, you can ignore this email.`,
      html: `
        <div style="font-family: Arial, sans-serif; max-width: 520px; margin: 0 auto; padding: 24px; background: #f4f6f8;">
          <div style="background: #ffffff; padding: 36px; border-radius: 16px; border: 1px solid #e2e8f0;">
            <h2 style="color: #F0632E; margin: 0 0 8px 0; font-size: 22px;">⚡ LocalBoost</h2>
            <p style="color: #4a5568; font-size: 15px; margin-bottom: 24px;">
              Enter this code to verify your email address:
            </p>
            <div style="
              background: #12122B;
              color: #ffffff;
              font-size: 38px;
              font-weight: bold;
              letter-spacing: 14px;
              text-align: center;
              padding: 22px 16px;
              border-radius: 12px;
              margin-bottom: 24px;
            ">${code}</div>
            <p style="color: #718096; font-size: 13px;">
              ⏰ This code expires in <strong>${OTP_EXPIRY_MINUTES} minutes</strong>.
            </p>
            <p style="color: #a0aec0; font-size: 12px;">
              If you didn't request this code, please ignore this email — your account is safe.
            </p>
            <hr style="border: none; border-top: 1px solid #e2e8f0; margin: 24px 0 12px;" />
            <p style="color: #cbd5e0; font-size: 11px; text-align: center; margin: 0;">
              LocalBoost — Discover local deals near you
            </p>
          </div>
        </div>
      `,
    };

    try {
      const info = await transporter.sendMail(mailOptions);
      functions.logger.info("OTP email sent via Gmail", {
        email,
        messageId: info.messageId,
      });
    } catch (error) {
      functions.logger.error("OTP email send FAILED", {
        email,
        error: error.message,
      });
      throw new functions.https.HttpsError(
        "internal",
        "Failed to send verification email. Please try again."
      );
    }

    return { success: true };
  });

exports.verifyOtpEmail = functions.https.onCall(async (data, context) => {
  const email = (data.email || "").trim().toLowerCase();
  const submittedCode = (data.code || "").trim();

  if (!email || !submittedCode) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Email and code are required."
    );
  }

  const docRef = db.collection("otp_verifications").doc(email);
  const snap = await docRef.get();

  if (!snap.exists) {
    throw new functions.https.HttpsError(
      "not-found",
      "No verification code found for this email. Please request a new one."
    );
  }

  const record = snap.data();

  if (record.attempts >= MAX_VERIFY_ATTEMPTS) {
    throw new functions.https.HttpsError(
      "resource-exhausted",
      "Too many incorrect attempts. Please request a new code."
    );
  }

  if (record.expiresAt.toDate() < new Date()) {
    throw new functions.https.HttpsError(
      "deadline-exceeded",
      "This code has expired. Please request a new one."
    );
  }

  const submittedHash = hashCode(submittedCode);

  if (submittedHash !== record.codeHash) {
    await docRef.update({ attempts: admin.firestore.FieldValue.increment(1) });
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Incorrect code. Please try again."
    );
  }

  await docRef.update({ verified: true });

  // Mark emailVerified: true in users collection
  const userQuery = await db
    .collection("users")
    .where("email", "==", email)
    .limit(1)
    .get();
  if (!userQuery.empty) {
    await userQuery.docs[0].ref.update({ emailVerified: true });
  }

  // Also mark in businesses collection
  const businessQuery = await db
    .collection("businesses")
    .where("email", "==", email)
    .limit(1)
    .get();
  if (!businessQuery.empty) {
    await businessQuery.docs[0].ref.update({ emailVerified: true });
  }

  await docRef.delete();

  return { success: true };
});
