// Mirrors the backend @StrongPassword rule (the server is still the source of truth).
export function passwordChecks(p = '') {
  return [
    { label: '8-72 characters', ok: p.length >= 8 && p.length <= 72 },
    { label: 'Uppercase letter', ok: /[A-Z]/.test(p) },
    { label: 'Lowercase letter', ok: /[a-z]/.test(p) },
    { label: 'A number', ok: /\d/.test(p) },
    { label: 'A special character', ok: /[^A-Za-z0-9\s]/.test(p) },
    { label: 'No spaces', ok: p.length > 0 && !/\s/.test(p) },
  ];
}

export const isStrongPassword = (p) => passwordChecks(p).every((c) => c.ok);
