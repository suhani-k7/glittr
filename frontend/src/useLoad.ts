import { useCallback, useEffect, useRef, useState } from 'react';

/**
 * Loads data when the page opens and whenever `key` changes. With refreshMs it also reloads
 * on a timer, which is how order pages pick up status changes.
 */
export function useLoad<T>(load: () => Promise<T>, key: string | number = '', refreshMs?: number) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState('');
  const latestLoad = useRef(load);
  latestLoad.current = load;
  const latestRequest = useRef(0);

  const reload = useCallback(async () => {
    const request = ++latestRequest.current;
    try {
      const result = await latestLoad.current();
      // Ignore a slow answer if a newer request has started since.
      if (request === latestRequest.current) {
        setData(result);
        setError('');
      }
    } catch (e) {
      if (request === latestRequest.current) {
        setError((e as Error).message);
      }
    }
  }, []);

  useEffect(() => {
    setData(null);
    void reload();
    const timer = refreshMs ? setInterval(() => void reload(), refreshMs) : undefined;
    return () => {
      clearInterval(timer);
      latestRequest.current++;
    };
  }, [key, refreshMs, reload]);

  return { data, error, reload };
}
