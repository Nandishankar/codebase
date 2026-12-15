import { createBrowserRouter, RouterProvider } from 'react-router-dom';
import LoginScreen from '@/screens/LoginScreen';
import RegisterScreen from '@/screens/RegisterScreen';
import KeySetupScreen from '@/screens/KeySetupScreen';
import DashboardScreen from '@/screens/DashboardScreen';
import AssetListScreen from '@/screens/AssetListScreen';
import RegisterAssetScreen from '@/screens/RegisterAssetScreen';
import NewHandoffScreen from '@/screens/NewHandoffScreen';
import AcceptHandoffScreen from '@/screens/AcceptHandoffScreen';
import CustodyTimelineScreen from '@/screens/CustodyTimelineScreen';
import ExportScreen from '@/screens/ExportScreen';
import SyncScreen from '@/screens/SyncScreen';
import ConflictsScreen from '@/screens/ConflictsScreen';
import DisputesScreen from '@/screens/DisputesScreen';
import AdminScreen from '@/screens/AdminScreen';
import NotificationsScreen from '@/screens/NotificationsScreen';
import ReportsScreen from '@/screens/ReportsScreen';

const router = createBrowserRouter([
  { path: '/', element: <DashboardScreen /> },
  { path: '/login', element: <LoginScreen /> },
  { path: '/register', element: <RegisterScreen /> },
  { path: '/keys/setup', element: <KeySetupScreen /> },
  { path: '/assets', element: <AssetListScreen /> },
  { path: '/assets/register', element: <RegisterAssetScreen /> },
  { path: '/assets/new-handoff', element: <NewHandoffScreen /> },
  { path: '/assets/:assetId/timeline', element: <CustodyTimelineScreen /> },
  { path: '/transfers/:id/accept', element: <AcceptHandoffScreen /> },
  { path: '/export', element: <ExportScreen /> },
  { path: '/sync', element: <SyncScreen /> },
  { path: '/conflicts', element: <ConflictsScreen /> },
  { path: '/disputes', element: <DisputesScreen /> },
  { path: '/admin', element: <AdminScreen /> },
  { path: '/notifications', element: <NotificationsScreen /> },
  { path: '/reports', element: <ReportsScreen /> },
]);

export default function AppRouter() {
  return <RouterProvider router={router} />;
}
