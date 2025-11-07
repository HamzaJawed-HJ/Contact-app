import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { userAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { toast } from 'react-toastify';
import { FaUser, FaEnvelope, FaPhone, FaKey, FaArrowLeft, FaSignOutAlt } from 'react-icons/fa';
import Navbar from '../components/Navbar';
import ChangePasswordModal from '../components/ChangePasswordModal';

const Profile = () => {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const [profileData, setProfileData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showChangePasswordModal, setShowChangePasswordModal] = useState(false);

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      const response = await userAPI.getProfile();
      setProfileData(response.data.data);
    } catch (error) {
      toast.error('Failed to fetch profile');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50">
        <Navbar />
        <div className="flex justify-center items-center py-20">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
        </div>
      </div>
    );
  }

  return (
    <>
      <div className="min-h-screen bg-gray-50">
        <Navbar />

        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <button
            onClick={() => navigate('/contacts')}
            className="flex items-center gap-2 text-primary-600 hover:text-primary-700 mb-6"
          >
            <FaArrowLeft />
            Back to Contacts
          </button>

          <div className="bg-white rounded-lg shadow-lg overflow-hidden">
            <div className="bg-gradient-to-r from-primary-500 to-primary-600 px-6 py-8 text-white">
              <div className="flex items-center gap-4">
                <div className="w-20 h-20 bg-white rounded-full flex items-center justify-center text-primary-600 text-3xl font-bold">
                  {profileData?.firstName?.charAt(0) || profileData?.email?.charAt(0) || 'U'}
                </div>
                <div>
                  <h1 className="text-2xl font-bold">
                    {profileData?.firstName && profileData?.lastName
                      ? `${profileData.firstName} ${profileData.lastName}`
                      : 'User Profile'}
                  </h1>
                  <p className="text-primary-100 mt-1">Manage your account</p>
                </div>
              </div>
            </div>

            <div className="p-6 space-y-6">
              <div>
                <h2 className="text-lg font-semibold text-gray-900 mb-4">
                  Personal Information
                </h2>
                <div className="space-y-4">
                  <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                    <FaUser className="text-primary-600 text-xl" />
                    <div>
                      <p className="text-sm text-gray-500">Full Name</p>
                      <p className="font-medium text-gray-900">
                        {profileData?.firstName && profileData?.lastName
                          ? `${profileData.firstName} ${profileData.lastName}`
                          : 'Not provided'}
                      </p>
                    </div>
                  </div>

                  {profileData?.email && (
                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                      <FaEnvelope className="text-primary-600 text-xl" />
                      <div>
                        <p className="text-sm text-gray-500">Email Address</p>
                        <p className="font-medium text-gray-900">{profileData.email}</p>
                      </div>
                    </div>
                  )}

                  {profileData?.phoneNumber && (
                    <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                      <FaPhone className="text-primary-600 text-xl" />
                      <div>
                        <p className="text-sm text-gray-500">Phone Number</p>
                        <p className="font-medium text-gray-900">{profileData.phoneNumber}</p>
                      </div>
                    </div>
                  )}
                </div>
              </div>

              <div>
                <h2 className="text-lg font-semibold text-gray-900 mb-4">
                  Security
                </h2>
                <button
                  onClick={() => setShowChangePasswordModal(true)}
                  className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors w-full"
                >
                  <FaKey className="text-primary-600 text-xl" />
                  <div className="text-left">
                    <p className="font-medium text-gray-900">Change Password</p>
                    <p className="text-sm text-gray-500">Update your password</p>
                  </div>
                </button>
              </div>

              <div className="border-t border-gray-200 pt-6">
                <button
                  onClick={handleLogout}
                  className="flex items-center justify-center gap-3 w-full px-4 py-3 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors"
                >
                  <FaSignOutAlt />
                  Logout
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      {showChangePasswordModal && (
        <ChangePasswordModal onClose={() => setShowChangePasswordModal(false)} />
      )}
    </>
  );
};

export default Profile;