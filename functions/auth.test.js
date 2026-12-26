"use strict";

const { test } = require("node:test");
const assert = require("node:assert/strict");
const {
  OWNER_SUBCOLLECTIONS,
  resolveVerifiedCaller,
  requireSignedInOwner,
  deleteOwnerSubcollections,
} = require("./auth");

test("resolveVerifiedCaller requires App Check and upgrades identity with Auth ID token", async () => {
  const verifiers = {
    verifyAppCheckToken: async (token) => (token === "ac-ok" ? { appId: "android-app-1" } : null),
    verifyIdToken: async (token) => (token === "id-ok" ? { uid: "user-42" } : null),
  };

  assert.equal(await resolveVerifiedCaller({}, verifiers), null);
  assert.equal(await resolveVerifiedCaller({ Authorization: "Bearer id-ok" }, verifiers), null);
  assert.equal(await resolveVerifiedCaller({ "X-Firebase-AppCheck": "ac-bad" }, verifiers), null);

  const appOnly = await resolveVerifiedCaller({ "X-Firebase-AppCheck": "ac-ok" }, verifiers);
  assert.deepEqual(appOnly, { callerId: "app:android-app-1", appId: "android-app-1", uid: null });

  const signedIn = await resolveVerifiedCaller(
    { "X-Firebase-AppCheck": "ac-ok", Authorization: "Bearer id-ok" },
    verifiers
  );
  assert.deepEqual(signedIn, { callerId: "uid:user-42", appId: "android-app-1", uid: "user-42" });

  assert.equal(
    await resolveVerifiedCaller({ "X-Firebase-AppCheck": "ac-ok", Authorization: "Bearer id-bad" }, verifiers),
    null
  );
});

test("requireSignedInOwner rejects App-Check-only callers", async () => {
  const fakeAdmin = {
    appCheck: () => ({ verifyToken: async () => ({ appId: "android-app-1" }) }),
    auth: () => ({ verifyIdToken: async (t) => (t === "valid" ? { uid: "owner-1" } : Promise.reject(new Error("bad"))) }),
  };

  const anonReq = { header: (k) => (k === "X-Firebase-AppCheck" ? "ac-ok" : "") };
  assert.equal(await requireSignedInOwner(anonReq, fakeAdmin), null);

  const ownerReq = {
    header: (k) => {
      if (k === "X-Firebase-AppCheck") return "ac-ok";
      if (k === "Authorization") return "Bearer valid";
      return "";
    },
  };
  assert.deepEqual(await requireSignedInOwner(ownerReq, fakeAdmin), {
    callerId: "uid:owner-1",
    appId: "android-app-1",
    uid: "owner-1",
  });
});

test("deleteOwnerSubcollections deletes only the verified owner documents", async () => {
  const store = new Map([
    ["users/u1/tutor_messages/m1", true],
    ["users/u1/tutor_messages/m2", true],
    ["users/u1/tutor_errors/e1", true],
    ["users/u2/tutor_messages/m9", true],
  ]);

  const fakeDb = {
    collection: (root) => ({
      doc: (uid) => ({
        collection: (sub) => ({
          limit: () => ({
            get: async () => {
              const prefix = `${root}/${uid}/${sub}/`;
              const docs = [...store.keys()]
                .filter((key) => key.startsWith(prefix))
                .map((key) => ({ ref: key }));
              return { empty: docs.length === 0, docs };
            },
          }),
        }),
      }),
    }),
    batch: () => {
      const pending = [];
      return {
        delete: (ref) => pending.push(ref),
        commit: async () => {
          pending.forEach((ref) => store.delete(ref));
        },
      };
    },
  };

  const result = await deleteOwnerSubcollections(fakeDb, "u1", OWNER_SUBCOLLECTIONS);
  assert.equal(result.deletedCount, 3);
  assert.equal(result.subcollections.tutor_messages, 2);
  assert.equal(result.subcollections.tutor_errors, 1);
  assert.equal(store.has("users/u2/tutor_messages/m9"), true);
});
