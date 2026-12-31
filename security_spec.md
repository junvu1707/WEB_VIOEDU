# Security Specification: Single-Device VIP Activation

## Data Invariants
1. **1 Code = 1 Device**: Every `/vip_activations/{codeId}` document uses the exact uppercase VIP code as its document ID (`^V[123][0-9]_[A-Z0-9]{5}_[0-9]{3,7}$`). Once created, `code`, `ownerUid`, `deviceId`, `vipTier`, `targetGrade`, and `createdAt` are immutable for regular users.
2. **Verified Identity**: All reads/writes require `request.auth != null && request.auth.token.email_verified == true`.
3. **No PII Exposure**: `/vip_activations` stores no email/phone/address; `get` and `list` are restricted to `resource.data.ownerUid == request.auth.uid` or `isAdmin()`.
4. **Terminal Revocation**: Once `status == 'revoked'`, regular users can never update the document back to `active`; only Admin can revoke, reactivate, or delete a binding to transfer a device.
5. **Temporal Integrity**: `createdAt == request.time` on create; `lastSeenAt == request.time` on create and update.

## Dirty Dozen Adversarial Payloads (Must Return PERMISSION_DENIED)
1. **Unauthenticated Create**: Create `/vip_activations/V14_ABC12_001` with `auth == null`.
2. **Unverified Email Create**: Create with `auth.token.email_verified == false`.
3. **Spoofed Owner UID**: Authenticated as `uidA`, create with `ownerUid: "uidB"`.
4. **Invalid Code Pattern / ID Poisoning**: Create `/vip_activations/INVALID_CODE_123` or 200-char ID.
5. **Code Mismatch**: Create `/vip_activations/V14_ABC12_001` with `code: "V14_XYZ99_002"`.
6. **Shadow Field Injection**: Create valid payload plus extra key `isAdmin: true` or `isVerified: true`.
7. **Device Hijack Update**: Authenticated as `uidA`, attempt `update` changing `deviceId` to `"device-B"`.
8. **Cross-User Read (Data Scraping)**: Authenticated as `uidB`, `get` or `list` `/vip_activations/V14_ABC12_001` owned by `uidA`.
9. **Client Timestamp Forgery**: Create or update with client-supplied `createdAt` / `lastSeenAt` != `request.time`.
10. **Status Escalation on Create**: Create with `status: "revoked"` or arbitrary status `"lifetime"`.
11. **Terminal State Bypass**: Regular user updates a document where `existing().status == 'revoked'`.
12. **Self-Assigned Admin**: Non-admin user creates `/admins/{request.auth.uid}` or spoofs admin email with `email_verified: false`.
