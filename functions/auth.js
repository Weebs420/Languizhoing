"use strict";

/**
 * Shared server-side caller verification and owner-scoped deletion helpers
 * for all Bhasha AI Cloud Functions endpoints.
 */

const OWNER_SUBCOLLECTIONS = Object.freeze([
  "tutor_profile",
  "tutor_personas",
  "tutor_messages",
  "tutor_errors",
  "tutor_teaching_experience",
  "communication_summary",
]);

function readHeader(req, name) {
  if (!req) return "";
  if (typeof req.header === "function") {
    return req.header(name) || "";
  }
  const headers = req.headers;
  if (!headers) return "";
  const target = name.toLowerCase();
  for (const key of Object.keys(headers)) {
    if (key.toLowerCase() === target) {
      const value = headers[key];
      return typeof value === "string" ? value : "";
    }
  }
  return "";
}

/**
 * Requires a valid Firebase App Check token on every endpoint.
 * If an Authorization Bearer token is also present, it must verify cleanly
 * and upgrades the quota identity from `app:<appId>` to `uid:<uid>`.
 */
async function resolveVerifiedCaller(headers, verifiers) {
  const appCheckToken = readHeader({ headers }, "X-Firebase-AppCheck").trim();
  if (!appCheckToken) {
    return null;
  }

  let appId = null;
  try {
    const decodedAppCheck = await verifiers.verifyAppCheckToken(appCheckToken);
    if (!decodedAppCheck || typeof decodedAppCheck.appId !== "string" || !decodedAppCheck.appId.trim()) {
      return null;
    }
    appId = decodedAppCheck.appId.trim();
  } catch {
    return null;
  }

  let uid = null;
  let callerId = `app:${appId}`;

  const authHeader = readHeader({ headers }, "Authorization").trim();
  if (authHeader) {
    if (!authHeader.startsWith("Bearer ")) {
      return null;
    }
    const idToken = authHeader.slice("Bearer ".length).trim();
    if (!idToken) {
      return null;
    }
    try {
      const decodedUser = await verifiers.verifyIdToken(idToken);
      if (!decodedUser || typeof decodedUser.uid !== "string" || !decodedUser.uid.trim()) {
        return null;
      }
      uid = decodedUser.uid.trim();
      callerId = `uid:${uid}`;
    } catch {
      return null;
    }
  }

  return { callerId, appId, uid };
}

async function verifyCallerWithAppCheck(req, admin) {
  return resolveVerifiedCaller(
    {
      "X-Firebase-AppCheck": readHeader(req, "X-Firebase-AppCheck"),
      Authorization: readHeader(req, "Authorization"),
    },
    {
      verifyAppCheckToken: (token) => admin.appCheck().verifyToken(token),
      verifyIdToken: (token) => admin.auth().verifyIdToken(token, true),
    }
  );
}

/**
 * Requires BOTH valid App Check AND a verified Firebase Auth ID token.
 * Used for owner-scoped destructive operations like cloud account data deletion.
 */
async function requireSignedInOwner(req, admin) {
  const verified = await verifyCallerWithAppCheck(req, admin);
  if (!verified || !verified.uid) {
    return null;
  }
  return verified;
}

/**
 * Deletes every document inside the verified owner's known subcollections
 * using bounded Firestore write batches (max 400 docs per batch).
 */
async function deleteOwnerSubcollections(db, uid, subcollections = OWNER_SUBCOLLECTIONS) {
  if (!db || typeof uid !== "string" || !uid.trim()) {
    throw new Error("A valid Firestore instance and owner uid are required.");
  }
  const safeUid = uid.trim();
  const counts = {};
  let totalDeleted = 0;

  for (const name of subcollections) {
    let subDeleted = 0;
    while (true) {
      const snapshot = await db
        .collection("users")
        .doc(safeUid)
        .collection(name)
        .limit(400)
        .get();
      if (!snapshot || snapshot.empty) break;
      const batch = db.batch();
      for (const doc of snapshot.docs) {
        batch.delete(doc.ref);
      }
      await batch.commit();
      subDeleted += snapshot.docs.length;
      if (snapshot.docs.length < 400) break;
    }
    counts[name] = subDeleted;
    totalDeleted += subDeleted;
  }

  return { deletedCount: totalDeleted, subcollections: counts };
}

module.exports = {
  OWNER_SUBCOLLECTIONS,
  resolveVerifiedCaller,
  verifyCallerWithAppCheck,
  requireSignedInOwner,
  deleteOwnerSubcollections,
};
