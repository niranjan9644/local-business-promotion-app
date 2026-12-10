'use client';

import React, { useEffect, useRef, useState } from 'react';
import { useRouter } from 'next/navigation';
import { doc, getDoc } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useAuth } from '@/context/AuthContext';
import Navbar from '@/components/Navbar';
import BottomNav from '@/components/BottomNav';

export default function MerchantScannerPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();
  const videoRef = useRef<HTMLVideoElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const animFrameRef = useRef<number>(0);

  const [status, setStatus] = useState<'idle' | 'scanning' | 'validating' | 'success' | 'invalid'>('idle');
  const [errorMsg, setErrorMsg] = useState('');
  const [redemptionData, setRedemptionData] = useState<any>(null);
  const [cameraError, setCameraError] = useState('');
  const [manualCode, setManualCode] = useState('');

  useEffect(() => {
    if (!authLoading && !user) {
      router.push('/auth/login');
    }
  }, [authLoading, user, router]);

  const stopCamera = () => {
    cancelAnimationFrame(animFrameRef.current);
    streamRef.current?.getTracks().forEach((t) => t.stop());
    streamRef.current = null;
  };

  const startCamera = async () => {
    setCameraError('');
    setErrorMsg('');
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: {
          facingMode: { ideal: 'environment' },
          width: { ideal: 1280 },
          height: { ideal: 720 },
        },
      });
      streamRef.current = stream;
      setStatus('scanning');
      setTimeout(async () => {
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
          await videoRef.current.play();
          scanLoop();
        }
      }, 50);
    } catch (_) {
      setCameraError(
        'Camera access denied or unavailable. Allow camera permission or validate a voucher ID below.'
      );
    }
  };

  const scanLoop = async () => {
    const jsQR = (await import('jsqr')).default;
    const BarcodeDetectorCtor = (window as any).BarcodeDetector;
    const nativeDetector = BarcodeDetectorCtor
      ? new BarcodeDetectorCtor({ formats: ['qr_code'] })
      : null;

    const tick = async () => {
      if (!videoRef.current || !canvasRef.current) return;
      const video = videoRef.current;
      const canvas = canvasRef.current;

      if (video.readyState === video.HAVE_ENOUGH_DATA) {
        if (nativeDetector) {
          try {
            const barcodes = await nativeDetector.detect(video);
            if (barcodes?.length > 0 && barcodes[0].rawValue) {
              handleQRCode(barcodes[0].rawValue);
              return;
            }
          } catch (_) {}
        }

        const ctx = canvas.getContext('2d');
        if (ctx) {
          canvas.width = video.videoWidth;
          canvas.height = video.videoHeight;
          ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
          const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
          const code = jsQR(imageData.data, imageData.width, imageData.height, {
            inversionAttempts: 'dontInvert',
          });
          if (code?.data) {
            handleQRCode(code.data);
            return;
          }
        }
      }
      animFrameRef.current = requestAnimationFrame(tick);
    };
    animFrameRef.current = requestAnimationFrame(tick);
  };

  const handleQRCode = async (raw: string) => {
    stopCamera();
    setStatus('validating');
    setErrorMsg('');

    let offerId = '';
    let userId = '';
    let redemptionId = '';

    const trimmed = raw.trim();
    try {
      if (trimmed.startsWith('lb_redeem://')) {
        const parts = trimmed.replace('lb_redeem://', '').split('/');
        offerId = parts[0] || '';
        userId = parts[1] || '';
        redemptionId = parts[2] || '';
      } else if (trimmed.startsWith('{')) {
        const parsed = JSON.parse(trimmed);
        offerId = parsed.offerId || '';
        userId = parsed.userId || '';
        redemptionId = parsed.redemptionId || '';
      } else {
        redemptionId = trimmed;
      }
    } catch (_) {
      setStatus('invalid');
      setErrorMsg('QR payload is not a valid LocalBoost voucher.');
      return;
    }

    try {
      // 1. Validate against /redemptions/{redemptionId} if present
      if (redemptionId) {
        const rSnap = await getDoc(doc(db, 'redemptions', redemptionId));
        if (rSnap.exists()) {
          const rData = rSnap.data();
          if (rData.businessId !== user?.uid) {
            setStatus('invalid');
            setErrorMsg('This redemption belongs to a different business.');
            return;
          }
          setRedemptionData({
            redemptionId: rSnap.id,
            offerId: rData.offerId,
            userId: rData.userId,
            userName: rData.userName || rData.userId,
            businessName: rData.businessName,
            discount: rData.discount,
            discountText: rData.discount ? `${rData.discount}% OFF` : 'Verified Voucher',
            status: rData.status || 'claimed',
          });
          setStatus('success');
          return;
        }
      }

      // 2. Fallback: validate against /offers/{offerId || trimmed}
      const targetOfferId = offerId || trimmed;
      if (!targetOfferId) {
        setStatus('invalid');
        setErrorMsg('Voucher ID missing.');
        return;
      }

      const offerSnap = await getDoc(doc(db, 'offers', targetOfferId));
      if (!offerSnap.exists()) {
        setStatus('invalid');
        setErrorMsg('No matching /redemptions or /offers document found in Firestore.');
        return;
      }

      const offerData = offerSnap.data();
      if (offerData.businessId !== user?.uid) {
        setStatus('invalid');
        setErrorMsg('This offer does not belong to your business.');
        return;
      }

      const exp = offerData.expiresAt || offerData.endAt;
      const expMs = exp?.toMillis?.() ?? (exp?.seconds ? exp.seconds * 1000 : Infinity);
      if (expMs < Date.now()) {
        setStatus('invalid');
        setErrorMsg('This flash offer has expired.');
        return;
      }

      setRedemptionData({
        offerId: offerSnap.id,
        userId: userId || 'Customer',
        businessName: offerData.businessName,
        discount: offerData.discount ?? offerData.value,
        discountText:
          offerData.discountText || `${offerData.discount ?? offerData.value ?? 0}% OFF`,
        title: offerData.title,
      });
      setStatus('success');
    } catch (err: any) {
      setStatus('invalid');
      setErrorMsg(err?.message || 'Error validating voucher against Firestore.');
    }
  };

  const reset = () => {
    setStatus('idle');
    setRedemptionData(null);
    setErrorMsg('');
    setCameraError('');
  };

  useEffect(() => {
    return () => stopCamera();
  }, []);

  return (
    <div className="min-h-screen bg-[#FBF7F0] flex flex-col page-with-bottom-nav">
      <Navbar />
      <div className="navy-header px-5 py-6">
        <div className="max-w-lg mx-auto flex items-center gap-3">
          <button
            onClick={() => {
              stopCamera();
              router.back();
            }}
            className="w-8 h-8 rounded-xl bg-white/15 flex items-center justify-center text-white"
          >
            ←
          </button>
          <div>
            <h1 className="text-white font-black text-[17px]">QR Code Voucher Scanner</h1>
            <p className="text-white/60 text-[11px]">
              Decode customer QR &amp; validate against Firestore /redemptions or /offers
            </p>
          </div>
        </div>
      </div>

      <div className="flex-1 flex flex-col items-center px-4 py-6 max-w-lg mx-auto w-full">
        {status === 'scanning' && (
          <div
            className="relative w-full max-w-sm rounded-3xl overflow-hidden bg-black shadow-xl mb-4"
            style={{ aspectRatio: '1' }}
          >
            <video ref={videoRef} playsInline muted className="w-full h-full object-cover" />
            <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
              <div className="relative w-52 h-52">
                {[
                  'top-0 left-0 border-t-4 border-l-4',
                  'top-0 right-0 border-t-4 border-r-4',
                  'bottom-0 left-0 border-b-4 border-l-4',
                  'bottom-0 right-0 border-b-4 border-r-4',
                ].map((c, i) => (
                  <div key={i} className={`absolute w-8 h-8 border-[#F0632E] rounded-[4px] ${c}`} />
                ))}
              </div>
            </div>
            <button
              onClick={() => {
                stopCamera();
                setStatus('idle');
              }}
              className="absolute bottom-3 left-1/2 -translate-x-1/2 px-4 py-1.5 rounded-full bg-black/70 text-white text-xs font-bold"
            >
              Stop Camera
            </button>
          </div>
        )}

        <canvas ref={canvasRef} className="hidden" />

        {status === 'idle' && (
          <div className="w-full space-y-5 text-center">
            <div className="app-card py-7 space-y-4">
              <div className="text-5xl">📷</div>
              <h2 className="font-black text-[20px] text-[#111827]">Scan Customer QR</h2>
              <p className="text-[13px] text-[#6B7280]">
                Point your camera at the customer&apos;s voucher QR code to validate in real time.
              </p>
              {cameraError && <div className="flash-error text-left text-xs">{cameraError}</div>}
              <button className="btn-primary" onClick={startCamera}>
                📷 Open Camera Scanner
              </button>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                if (manualCode.trim()) handleQRCode(manualCode.trim());
              }}
              className="app-card space-y-3 text-left"
            >
              <p className="text-xs font-black text-[#111827] uppercase tracking-wider">
                Or Validate Voucher Payload / ID
              </p>
              <input
                type="text"
                value={manualCode}
                onChange={(e) => setManualCode(e.target.value)}
                placeholder="lb_redeem://offerId/userId or redemption ID"
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#E5E7EB] text-sm outline-none focus:border-[#F0632E]"
              />
              <button
                type="submit"
                className="w-full py-2.5 rounded-xl bg-[#12122B] text-white text-xs font-black"
              >
                Validate Voucher →
              </button>
            </form>
          </div>
        )}

        {status === 'validating' && (
          <div className="app-card w-full text-center py-8">
            <p className="font-bold text-sm text-[#111827]">Validating against Firestore…</p>
          </div>
        )}

        {status === 'success' && redemptionData && (
          <div className="w-full space-y-4">
            <div className="w-16 h-16 bg-[rgba(16,185,129,0.15)] rounded-full flex items-center justify-center text-3xl mx-auto">
              ✅
            </div>
            <h2 className="font-black text-[22px] text-center text-[#111827]">Valid Voucher!</h2>
            <div className="app-card space-y-1">
              <p className="text-[11px] font-black text-[#F0632E] uppercase tracking-widest">
                Verified Discount
              </p>
              <p className="font-black text-[28px] text-[#111827]">
                {redemptionData.discountText}
              </p>
              {redemptionData.redemptionId && (
                <p className="text-[12px] text-[#6B7280]">
                  Redemption ID: {redemptionData.redemptionId}
                </p>
              )}
              <p className="text-[12px] text-[#6B7280]">Offer ID: {redemptionData.offerId}</p>
              {redemptionData.userName && (
                <p className="text-[12px] text-[#6B7280]">Customer: {redemptionData.userName}</p>
              )}
            </div>
            <button className="btn-primary" onClick={reset}>
              Scan Another →
            </button>
          </div>
        )}

        {status === 'invalid' && (
          <div className="w-full space-y-4">
            <div className="w-16 h-16 bg-[rgba(239,68,68,0.1)] rounded-full flex items-center justify-center text-3xl mx-auto">
              ❌
            </div>
            <h2 className="font-black text-[20px] text-center text-[#111827]">Invalid Voucher</h2>
            <div className="flash-error">{errorMsg}</div>
            <button className="btn-primary" onClick={reset}>
              Try Again →
            </button>
          </div>
        )}
      </div>

      <BottomNav />
    </div>
  );
}
