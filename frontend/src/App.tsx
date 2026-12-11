import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import { AuthProvider } from "@/context/AuthContext";
import { DashboardPage } from "@/pages/DashboardPage";
import { LoginPage } from "@/pages/LoginPage";
import { RegisterPage } from "@/pages/RegisterPage";
import { EventEditorPage } from "@/pages/EventEditorPage";
import { ManageEventPage } from "@/pages/ManageEventPage";
import { PublicEventPage } from "@/pages/PublicEventPage";
import { VisitorPage } from "@/pages/VisitorPage";

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route element={<ProtectedRoute />}>
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/events/new" element={<EventEditorPage />} />
            <Route path="/events/:id/edit" element={<EventEditorPage />} />
            <Route path="/events/:id/manage" element={<ManageEventPage />} />
          </Route>

          <Route path="/event/:slug" element={<PublicEventPage />} />
          <Route path="/visitor" element={<VisitorPage />} />

          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
