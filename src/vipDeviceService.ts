import { signInWithPopup, signOut } from 'firebase/auth';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  limit,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
} from 'firebase/firestore';
import { auth, db, googleProvider, handleFirestoreError, OperationType } from './firebase';

const VIP_CODE_PATTERN = /^V([123])([0-9])_([A-Z0-9]{5})_([0-9]{3,7})$/;
const DEVICE_ID_STORAGE_KEY = 'vioedu_device_id';
const VIP_SESSION_STORAGE_KEY = 'vioedu_vip_session';

export type VipTierCode = 'VIP_LEVEL_1' | 'VIP_LEVEL_2' | 'SIEU_VIP';

export interface ParsedVipCode {
  code: string;
  vipTier: VipTierCode;
  tierLabel: string;
  targetGrade: number;
}

export interface VipActivationResult {
  success: boolean;
  message: string;
  parsed?: ParsedVipCode;
}

export function parseVipCode(rawCode: string): ParsedVipCode | null {
  const code = rawCode.trim().toUpperCase();
  const match = VIP_CODE_PATTERN.exec(code);
  if (!match) return null;

  const pkg = match[1];
  const gradeDigit = parseInt(match[2], 10);
  const vipTier: VipTierCode =
    pkg === '3' ? 'SIEU_VIP' : pkg === '2' ? 'VIP_LEVEL_2' : 'VIP_LEVEL_1';
  const tierLabel =
    pkg === '3' ? 'SIÊU VIP' : pkg === '2' ? 'VIP 2' : 'VIP 1';

  return {
    code,
    vipTier,
    tierLabel,
    targetGrade: gradeDigit >= 1 && gradeDigit <= 9 ? gradeDigit : 4,
  };
}

export function getOrCreateDeviceId(): string {
  const existing = localStorage.getItem(DEVICE_ID_STORAGE_KEY);
  if (existing && /^[a-zA-Z0-9_-]{8,128}$/.test(existing)) return existing;

  const rand =
    typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID().replace(/-/g, '')
      : `${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 12)}`;
  const deviceId = `dev_${rand}`.slice(0, 64);
  localStorage.setItem(DEVICE_ID_STORAGE_KEY, deviceId);
  return deviceId;
}

export function getDeviceLabel(): string {
  const ua = typeof navigator !== 'undefined' ? navigator.userAgent : 'Web';
  const platform =
    /Android/i.test(ua)
      ? 'Android'
      : /iPhone|iPad|iPod/i.test(ua)
        ? 'iOS'
        : /Windows/i.test(ua)
          ? 'Windows'
          : /Mac/i.test(ua)
            ? 'macOS'
            : 'Web';
  const browser =
    /SamsungBrowser/i.test(ua)
      ? 'Samsung Browser'
      : /Edg/i.test(ua)
        ? 'Edge'
        : /Chrome/i.test(ua)
          ? 'Chrome'
          : /Safari/i.test(ua)
            ? 'Safari'
            : 'Browser';
  return `${platform} - ${browser}`.slice(0, 120);
}

export async function signInWithGoogleAccount() {
  return signInWithPopup(auth, googleProvider);
}

export async function signOutGoogleAccount() {
  localStorage.removeItem(VIP_SESSION_STORAGE_KEY);
  return signOut(auth);
}

export async function activateVipCodeOnDevice(
  rawCode: string,
  rawStudentName: string
): Promise<VipActivationResult> {
  const parsed = parseVipCode(rawCode);
  if (!parsed) {
    return {
      success: false,
      message: 'Mã kích hoạt không đúng định dạng! Mẫu đúng: V14_X7K92_001 hoặc V30_SVIP1_001.',
    };
  }

  let user = auth.currentUser;
  if (!user) {
    try {
      const cred = await signInWithGoogleAccount();
      user = cred.user;
    } catch {
      return {
        success: false,
        message: 'Vui lòng đăng nhập tài khoản Google để xác thực mã VIP theo thiết bị.',
      };
    }
  }

  if (!user.emailVerified) {
    return {
      success: false,
      message: 'Tài khoản Google chưa xác minh email nên không thể kích hoạt mã VIP.',
    };
  }

  const deviceId = getOrCreateDeviceId();
  const deviceName = getDeviceLabel();
  const studentName = (rawStudentName.trim() || user.displayName || 'Học sinh Vio').slice(0, 80);
  const path = `vip_activations/${parsed.code}`;
  const ref = doc(db, 'vip_activations', parsed.code);

  let snap;
  try {
    snap = await getDoc(ref);
  } catch (error) {
    try {
      handleFirestoreError(error, OperationType.GET, path);
    } catch {
      return {
        success: false,
        message: 'Mã VIP này đã được kích hoạt trên thiết bị/tài khoản khác! Mỗi mã chỉ dùng cho 1 thiết bị.',
      };
    }
  }

  if (snap.exists()) {
    const data = snap.data();
    if (data.status !== 'active') {
      return {
        success: false,
        message: 'Mã VIP này đã bị khóa. Vui lòng liên hệ Admin Zalo 0972.170.786.',
      };
    }
    if (data.deviceId !== deviceId) {
      return {
        success: false,
        message: 'Mã VIP này đã được kích hoạt trên một thiết bị khác! Mỗi mã chỉ dùng cho 1 thiết bị.',
      };
    }
    try {
      await updateDoc(ref, {
        deviceName,
        studentName,
        lastSeenAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.UPDATE, path);
    }
  } else {
    try {
      await setDoc(ref, {
        code: parsed.code,
        ownerUid: user.uid,
        deviceId,
        deviceName,
        studentName,
        vipTier: parsed.vipTier,
        targetGrade: parsed.targetGrade,
        status: 'active',
        createdAt: serverTimestamp(),
        lastSeenAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, path);
    }
  }

  localStorage.setItem(
    VIP_SESSION_STORAGE_KEY,
    JSON.stringify({
      code: parsed.code,
      vipTier: parsed.vipTier,
      tierLabel: parsed.tierLabel,
      targetGrade: parsed.targetGrade,
      studentName,
    })
  );

  return {
    success: true,
    message: `Kích hoạt ${parsed.tierLabel} thành công và đã gắn cố định với thiết bị này!`,
    parsed,
  };
}

export async function verifySavedVipSession(): Promise<ParsedVipCode | null> {
  const user = auth.currentUser;
  const raw = localStorage.getItem(VIP_SESSION_STORAGE_KEY);
  if (!user || !user.emailVerified || !raw) return null;

  let saved: { code?: string };
  try {
    saved = JSON.parse(raw);
  } catch {
    localStorage.removeItem(VIP_SESSION_STORAGE_KEY);
    return null;
  }

  const parsed = saved.code ? parseVipCode(saved.code) : null;
  if (!parsed) {
    localStorage.removeItem(VIP_SESSION_STORAGE_KEY);
    return null;
  }

  const deviceId = getOrCreateDeviceId();
  const path = `vip_activations/${parsed.code}`;
  try {
    const snap = await getDoc(doc(db, 'vip_activations', parsed.code));
    if (!snap.exists()) {
      localStorage.removeItem(VIP_SESSION_STORAGE_KEY);
      return null;
    }
    const data = snap.data();
    if (data.status === 'active' && data.deviceId === deviceId && data.ownerUid === user.uid) {
      return parsed;
    }
    localStorage.removeItem(VIP_SESSION_STORAGE_KEY);
    return null;
  } catch (error) {
    handleFirestoreError(error, OperationType.GET, path);
  }
}

export async function adminListActivations() {
  const path = 'vip_activations';
  try {
    const q = query(collection(db, path), limit(50));
    const snap = await getDocs(q);
    return snap.docs.map((d) => ({ id: d.id, ...d.data() }));
  } catch (error) {
    handleFirestoreError(error, OperationType.LIST, path);
  }
}

export async function adminReleaseDevice(codeId: string) {
  const path = `vip_activations/${codeId}`;
  try {
    await deleteDoc(doc(db, 'vip_activations', codeId));
  } catch (error) {
    handleFirestoreError(error, OperationType.DELETE, path);
  }
}
