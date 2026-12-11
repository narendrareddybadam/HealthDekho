
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";

import LoginPage from "./pages/auth/LoginPage";
import AppLayout from "./components/layout/AppLayout";

import DashboardPage from "./pages/customer/DashboardPage";
import AvailableProductsPage from "./pages/customer/AvailableProductsPage";
import RecommendationsPage from "./pages/customer/RecommendationsPage";

import ProtectedRoute from "./components/common/ProtectedRoute";
import PaymentsPage from "./pages/customer/PaymentsPage";
import PolicyRegistrationPage from "./pages/customer/PolicyRegistrationPage";
import PolicySearchPage from "./pages/customer/PolicySearchPage";
function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public Route */}
        <Route path="/login" element={<LoginPage />} />

        {/* Protected Customer Routes */}
        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>

            {/* Customer Dashboard */}
            <Route
              path="/dashboard"
              element={<DashboardPage />}
            />

            {/* Available Insurance Products */}
            <Route
              path="/products"
              element={<AvailableProductsPage />}
            />

            {/* AI Insurance Recommendations */}
            <Route
              path="/recommendations"
              element={<RecommendationsPage />}
            />
            {/* Policy Registration */}
           <Route
              path="/register"
              element={<PolicyRegistrationPage />}
            />
            <Route
              path="/payments"
              element={<PaymentsPage />}
            />
            <Route
              path="/policy-search"
              element={<PolicySearchPage />}
            />

          </Route>
        </Route>

        {/* Default Route */}
        <Route
          path="/"
          element={<Navigate to="/login" replace />}
        />

        {/* Unknown Routes */}
        <Route
          path="*"
          element={<Navigate to="/login" replace />}
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
