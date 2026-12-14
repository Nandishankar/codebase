export function isOnline(): boolean {
  return typeof navigator !== 'undefined' && navigator.onLine;
}

export function listenForOnlineStatus(callback: (online: boolean) => void): () => void {
  if (typeof window === 'undefined') {
    return () => {};
  }

  const handleChange = () => callback(isOnline());
  window.addEventListener('online', handleChange);
  window.addEventListener('offline', handleChange);

  return () => {
    window.removeEventListener('online', handleChange);
    window.removeEventListener('offline', handleChange);
  };
}
