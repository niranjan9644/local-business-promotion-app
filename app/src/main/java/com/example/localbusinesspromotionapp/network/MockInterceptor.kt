package com.example.localbusinesspromotionapp.network

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val uri = chain.request().url.toUri().toString()
        
        // Simulate network delay
        Thread.sleep(1000)

        val responseString = when {
            uri.endsWith("auth/login") -> """
                {
                    "token": "mock_jwt_token_123",
                    "userId": "user_456"
                }
            """.trimIndent()
            
            uri.endsWith("auth/change-password") -> "{}"
            
            uri.endsWith("home/feed") -> """
                {
                    "featuredOffers": [
                        {
                            "id": "1",
                            "title": "Brew & Bloom",
                            "subtitle": "500m • Cafe",
                            "badge": "⚡ 20% off",
                            "icon": "☕",
                            "bgColorHex": "#141414"
                        },
                        {
                            "id": "2",
                            "title": "Fresh Mornings",
                            "subtitle": "0.8km • Grocer",
                            "badge": "⚡ BOGO",
                            "icon": "🥦",
                            "bgColorHex": "#E8F5E9"
                        }
                    ],
                    "nearbyPlaces": [
                        {
                            "id": "101",
                            "name": "Brew & Bloom Coffee",
                            "description": "Cafe • 500m away",
                            "rating": 4.9,
                            "icon": "☕",
                            "isOpen": true
                        },
                        {
                            "id": "102",
                            "name": "Pizzeria Roma",
                            "description": "Restaurant • 0.7km",
                            "rating": 4.6,
                            "icon": "🍕",
                            "isOpen": true
                        },
                        {
                            "id": "103",
                            "name": "Fresh Mornings",
                            "description": "Grocery • 0.8km",
                            "rating": 4.5,
                            "icon": "🛒",
                            "isOpen": true
                        },
                        {
                            "id": "104",
                            "name": "CareFirst Pharmacy",
                            "description": "Health • 1.1km",
                            "rating": 4.7,
                            "icon": "💊",
                            "isOpen": true
                        }
                    ]
                }
            """.trimIndent()
            
            uri.endsWith("profile") && chain.request().method == "GET" -> """
                {
                    "firstName": "Arjun",
                    "lastName": "Kumar",
                    "username": "@arjunkumar",
                    "email": "arjun.k@email.com",
                    "phone": "+91 9876543210",
                    "city": "Chennai, Tamil Nadu",
                    "bio": "Foodie & local explorer. Always on the hunt for hidden gems in Chennai!",
                    "gender": "Male",
                    "initials": "AK",
                    "stats": {
                        "savedCount": 5,
                        "reviewsCount": 12,
                        "offersCount": 3
                    }
                }
            """.trimIndent()
            
            uri.endsWith("profile") && chain.request().method == "PUT" -> {
                val buffer = okio.Buffer()
                chain.request().body?.writeTo(buffer)
                buffer.readUtf8()
            }
            
            uri.endsWith("deals") -> """
                [
                  {
                    "id": "1",
                    "storeName": "Brew & Bloom Coffee",
                    "storeInfo": "500m • Cafe • Open now",
                    "dealString": "20%",
                    "badge": "Flash deal",
                    "colorHex": "#FF5733",
                    "expiresAt": "Ends in 1h 42m"
                  },
                  {
                    "id": "2",
                    "storeName": "Fresh Mornings",
                    "storeInfo": "0.8km • Grocer • Open now",
                    "dealString": "B1G1",
                    "badge": "Buy 1 Get 1",
                    "colorHex": "#10B981",
                    "expiresAt": "Ends in 4h 15m"
                  },
                  {
                    "id": "3",
                    "storeName": "The Salon",
                    "storeInfo": "1.2km • Beauty • Open now",
                    "dealString": "15%",
                    "badge": "Weekend special",
                    "colorHex": "#6366F1",
                    "expiresAt": "Ends in 2 days"
                  },
                  {
                    "id": "4",
                    "storeName": "Pizzeria Roma",
                    "storeInfo": "0.7km • Restaurant • Open",
                    "dealString": "₹99",
                    "badge": "Happy hour",
                    "colorHex": "#F59E0B",
                    "expiresAt": "Ends in 45m"
                  }
                ]
            """.trimIndent()
            
            uri.endsWith("deals/featured") -> """
                {
                  "id": "featured",
                  "type": "BUY ONE GET ONE",
                  "title": "Free Deal",
                  "subtitle": "Fresh Mornings • Grocery Store",
                  "bigTitle": "Buy 1 Get 1\nFree",
                  "description": "On all fresh produce & dairy items. No minimum order required.",
                  "bigCode": "B1G1",
                  "badges": [
                    { "text": "BOGO", "bgHex": "#E8F5E9", "textHex": "#4CAF50" },
                    { "text": "Fresh Produce", "bgHex": "#E8F5E9", "textHex": "#4CAF50" },
                    { "text": "Dairy", "bgHex": "#E8F5E9", "textHex": "#4CAF50" }
                  ],
                  "storeName": "Fresh Mornings",
                  "storeInfo": "0.8km away • Open until 8pm",
                  "storeRating": 4.5,
                  "storeStatus": "Open now",
                  "redeemSteps": [
                    { "num": 1, "title": "Add 2 eligible items", "description": "Pick any two fresh produce or dairy items in store" },
                    { "num": 2, "title": "Tap \"Claim offer\" below", "description": "A QR code will be generated for you" },
                    { "num": 3, "title": "Show QR at checkout", "description": "The lower-priced item will be deducted automatically" }
                  ],
                  "avgSaving": "₹85",
                  "redeemedCount": 312,
                  "terms": [
                    "Valid on fresh produce and dairy items only",
                    "Lower priced item is free",
                    "One offer per customer per day",
                    "Cannot be combined with other offers",
                    "Valid only at Fresh Mornings, Anna Nagar branch"
                  ],
                  "mainColorHex": "#FF5733"
                }
            """.trimIndent()

            uri.endsWith("saved") -> """
                [
                  {
                    "id": "1",
                    "name": "Brew & Bloom Coffee",
                    "desc": "Cafe • 500m",
                    "badge": "⚡ 20% off active",
                    "icon": "☕",
                    "iconBgHex": "#E8E8E8"
                  },
                  {
                    "id": "2",
                    "name": "The Salon",
                    "desc": "Beauty • 1.2km",
                    "badge": "⚡ 15% off active",
                    "icon": "💇‍♀️",
                    "iconBgHex": "#FFEBE8"
                  },
                  {
                    "id": "3",
                    "name": "Fresh Mornings",
                    "desc": "Grocery • 0.8km",
                    "badge": "BOGO active",
                    "icon": "🛒",
                    "iconBgHex": "#E8F5E9"
                  },
                  {
                    "id": "4",
                    "name": "Pizzeria Roma",
                    "desc": "Restaurant • 0.7km",
                    "badge": null,
                    "icon": "🍕",
                    "iconBgHex": "#FFF7ED"
                  },
                  {
                    "id": "5",
                    "name": "Petal Bakery",
                    "desc": "Bakery • 1.3km",
                    "badge": null,
                    "icon": "🧁",
                    "iconBgHex": "#F5F3FF"
                  }
                ]
            """.trimIndent()

            uri.contains("search") -> """
                [
                  {
                    "id": "1",
                    "name": "Brew & Bloom Coffee",
                    "desc": "Cafe • 500m • Open until 9pm",
                    "rating": 4.9,
                    "dist": "500m",
                    "badge": "⚡ 20% off",
                    "isBoosted": true,
                    "icon": "☕"
                  },
                  {
                    "id": "2",
                    "name": "Chai & Co.",
                    "desc": "Tea House • 0.6km • Open",
                    "rating": 4.7,
                    "dist": "0.6km",
                    "badge": "New",
                    "isBoosted": false,
                    "icon": "🫖"
                  },
                  {
                    "id": "3",
                    "name": "Petal Bakery & Café",
                    "desc": "Cafe • 0.9km • Open",
                    "rating": 4.5,
                    "dist": "0.9km",
                    "badge": "⚡ Buy 2 get 1",
                    "isBoosted": false,
                    "icon": "🧁"
                  },
                  {
                    "id": "4",
                    "name": "Juice Bar Junction",
                    "desc": "Health Cafe • 1.1km • Open",
                    "rating": 4.3,
                    "dist": "1.1km",
                    "badge": null,
                    "isBoosted": false,
                    "icon": "🥤"
                  },
                  {
                    "id": "5",
                    "name": "Sugar & Spice",
                    "desc": "Dessert Cafe • 1.4km • Closed",
                    "rating": 4.6,
                    "dist": "1.4km",
                    "badge": null,
                    "isBoosted": false,
                    "icon": "🍰"
                  }
                ]
            """.trimIndent()

            else -> "{}"
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .body(responseString.toResponseBody("application/json".toMediaTypeOrNull()))
            .addHeader("content-type", "application/json")
            .build()
    }
}
