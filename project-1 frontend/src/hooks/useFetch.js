import { useCallback, useEffect, useRef, useState } from 'react';
import { errorMessage } from '../api/client';

/**
 * Runs an async loader on mount and whenever `deps` change.
 * Returns { data, loading, error, reload, setData }. `loading` is only true until the first result
 * arrives, so later reloads refresh the data in place without unmounting the page.
 */
export default function useFetch(loader, deps = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const loaderRef = useRef(loader);
  loaderRef.current = loader;
  const hasData = useRef(false);

  const reload = useCallback(() => {
    let cancelled = false;
    if (!hasData.current) setLoading(true);
    setError(null);
    loaderRef
      .current()
      .then((result) => {
        if (cancelled) return;
        hasData.current = true;
        setData(result);
      })
      .catch((err) => !cancelled && setError(errorMessage(err)))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  // New deps (e.g. another course id) → show the loader again instead of the previous record.
  useEffect(() => {
    hasData.current = false;
    return reload();
  }, [reload]);

  return { data, loading, error, reload, setData };
}
