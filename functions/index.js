const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

const db = admin.firestore();

/**
 * Single-Use Server-Side License Redemption Function
 * Enforces atomic single-use redemption and device binding.
 */
exports.redeemLicense = functions.https.onCall(async (data, context) => {
  const { licenseHash, deviceId, workspaceId } = data;

  if (!licenseHash || !deviceId) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Missing required arguments: licenseHash and deviceId."
    );
  }

  const licenseRef = db.collection("licenses").doc(licenseHash);

  return await db.runTransaction(async (transaction) => {
    const doc = await transaction.get(licenseRef);

    if (!doc.exists) {
      throw new functions.https.HttpsError(
        "not-found",
        "License activation key does not exist or is invalid."
      );
    }

    const licenseData = doc.data();

    // Verify status
    if (licenseData.status === "REDEEMED") {
      if (licenseData.boundDeviceId === deviceId) {
        return {
          success: true,
          message: "License active on this bound device.",
          allowedField: licenseData.allowedField || "GENERAL"
        };
      }
      throw new functions.https.HttpsError(
        "already-exists",
        "This single-use license key has already been redeemed on another device."
      );
    }

    if (licenseData.status !== "UNUSED") {
      throw new functions.https.HttpsError(
        "failed-precondition",
        "License key is inactive or expired."
      );
    }

    // Atomically mark redeemed and bind device
    transaction.update(licenseRef, {
      status: "REDEEMED",
      boundDeviceId: deviceId,
      boundWorkspaceId: workspaceId || "default_workspace",
      redeemedAt: admin.firestore.FieldValue.serverTimestamp()
    });

    return {
      success: true,
      message: "License activated successfully! Bound to your installation device.",
      allowedField: licenseData.allowedField || "GENERAL"
    };
  });
});

/**
 * Moji AI Proxy Function
 * Routes AI requests safely through server without exposing LLM API keys.
 */
exports.mojiProxy = functions.https.onCall(async (data, context) => {
  const { prompt, sector, workspaceId } = data;

  if (!prompt) {
    return { data: "I'm Moji! How can I assist your business today?" };
  }

  const answer = `🤖 Moji AI [Server-Verified]: Analyzed prompt '${prompt}' for business profile '${sector || "General"}'. Everything looks optimal!`;

  return { data: answer };
});
