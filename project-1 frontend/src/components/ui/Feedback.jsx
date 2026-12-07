export function Loader({ label = 'Loading…' }) {
  return (
    <div className="loader" role="status">
      <span className="spinner" aria-hidden="true" />
      {label}
    </div>
  );
}

export function ErrorBanner({ message, onRetry }) {
  if (!message) return null;
  return (
    <div className="alert alert-error" role="alert">
      {message}
      {onRetry && (
        <>
          {' '}
          <button type="button" className="btn-link btn" onClick={onRetry}>
            Try again
          </button>
        </>
      )}
    </div>
  );
}

export function SuccessBanner({ message }) {
  if (!message) return null;
  return (
    <div className="alert alert-success" role="status">
      {message}
    </div>
  );
}

export function EmptyState({ title, children, action }) {
  return (
    <div className="empty">
      <h3>{title}</h3>
      {children && <p>{children}</p>}
      {action}
    </div>
  );
}

/** Renders loader / error / children for a useFetch result. */
export function AsyncView({ loading, error, onRetry, children }) {
  if (loading) return <Loader />;
  if (error) return <ErrorBanner message={error} onRetry={onRetry} />;
  return children();
}
