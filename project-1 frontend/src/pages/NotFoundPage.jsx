import { Link } from 'react-router-dom';
import { homePathFor, useAuth } from '../context/AuthContext';

export default function NotFoundPage() {
  const { user } = useAuth();
  return (
    <div className="card empty">
      <h3>Page not found</h3>
      <p>The page you are looking for does not exist.</p>
      <Link className="btn btn-primary" to={homePathFor(user)}>
        Back to dashboard
      </Link>
    </div>
  );
}
