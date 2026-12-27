import type { ReactNode } from 'react';
import { Link, Navigate, NavLink, Route, Routes, useLocation, useNavigate } from 'react-router-dom';
import type { Role } from './api';
import { useAuth } from './auth';
import { useCart } from './cart';
import CartPage from './pages/CartPage';
import LoginPage from './pages/LoginPage';
import OrderPage from './pages/OrderPage';
import OrdersPage from './pages/OrdersPage';
import RiderPage from './pages/RiderPage';
import ShopPage from './pages/ShopPage';
import StaffPage from './pages/StaffPage';

/** Hides pages from the wrong role. This is only for convenience: the backend does the real check. */
function RequireRole({ role, children }: { role: Role; children: ReactNode }) {
  const { user } = useAuth();
  const location = useLocation();
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (user.role !== role) return <Navigate to="/" replace />;
  return children;
}

function Home() {
  const { user } = useAuth();
  if (user?.role === 'STORE_STAFF') return <Navigate to="/staff" replace />;
  if (user?.role === 'RIDER') return <Navigate to="/rider" replace />;
  if (user?.role === 'ADMIN') return <p>Admin features are available through the API. See the README.</p>;
  return <ShopPage />;
}

export default function App() {
  const { user, signOut } = useAuth();
  const cart = useCart();
  const navigate = useNavigate();
  const isShopper = !user || user.role === 'CUSTOMER';

  function logOut() {
    signOut();
    cart.clear();
    navigate('/login');
  }

  return (
    <>
      <header>
        <Link to="/" className="brand">
          QuickDrop
        </Link>
        <nav>
          {isShopper && <NavLink to="/cart">Cart ({cart.count})</NavLink>}
          {user?.role === 'CUSTOMER' && <NavLink to="/orders">My orders</NavLink>}
          {user ? (
            <>
              <span className="muted">{user.fullName}</span>
              <button onClick={logOut}>Log out</button>
            </>
          ) : (
            <NavLink to="/login">Log in</NavLink>
          )}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/orders" element={<RequireRole role="CUSTOMER"><OrdersPage /></RequireRole>} />
          <Route path="/orders/:id" element={<RequireRole role="CUSTOMER"><OrderPage /></RequireRole>} />
          <Route path="/staff" element={<RequireRole role="STORE_STAFF"><StaffPage /></RequireRole>} />
          <Route path="/rider" element={<RequireRole role="RIDER"><RiderPage /></RequireRole>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
