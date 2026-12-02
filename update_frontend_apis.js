const fs = require('fs');

// 1. adminApi.js
const adminApiPath = 'c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/api/adminApi.js';
let adminApi = fs.readFileSync(adminApiPath, 'utf8').replace(/\r\n/g, '\n');

const profileMethods = `  uploadProfilePhoto: async (formData) => {
    const response = await axiosInstance.post('/api/v1/admin/me/photo', formData);
    return response.data;
  },

  deleteProfilePhoto: async () => {
    const response = await axiosInstance.delete('/api/v1/admin/me/photo');
    return response.data;
  },

  uploadCoverPhoto: async (formData) => {
    const response = await axiosInstance.post('/api/v1/admin/me/cover-photo', formData);
    return response.data;
  },

  deleteCoverPhoto: async () => {
    const response = await axiosInstance.delete('/api/v1/admin/me/cover-photo');
    return response.data;
  },`;

if (!adminApi.includes('uploadProfilePhoto:')) {
  const target = `updateSubAdminProfile: async (profileData) => {
    const response = await axiosInstance.put('/api/v1/admin/me', profileData);
    return response.data;
  },`;

  if (adminApi.includes(target)) {
    adminApi = adminApi.replace(target, target + '\n\n' + profileMethods);
    fs.writeFileSync(adminApiPath, adminApi, 'utf8');
    console.log('adminApi.js updated successfully!');
  } else {
    console.error('Target not found in adminApi.js');
  }
} else {
  console.log('adminApi.js already has uploadProfilePhoto');
}

// 2. instructorApi.js
const instApiPath = 'c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/api/instructorApi.js';
let instApi = fs.readFileSync(instApiPath, 'utf8').replace(/\r\n/g, '\n');

const instProfileMethods = `  updateProfile: async (profileData) => {
    const response = await axiosInstance.put("/api/v1/users/me", profileData);
    return response.data;
  },

  uploadProfilePhoto: async (file) => {
    const formData = new FormData();
    formData.append("file", file);
    const response = await axiosInstance.put("/api/v1/users/me/photo", formData);
    return response.data;
  },

  removeProfilePhoto: async () => {
    const response = await axiosInstance.delete("/api/v1/users/me/photo");
    return response.data;
  },

  uploadCoverPhoto: async (file) => {
    const formData = new FormData();
    formData.append("file", file);
    const response = await axiosInstance.put("/api/v1/users/me/cover-photo", formData);
    return response.data;
  },

  removeCoverPhoto: async () => {
    const response = await axiosInstance.delete("/api/v1/users/me/cover-photo");
    return response.data;
  },`;

if (!instApi.includes('uploadCoverPhoto:')) {
  const instTarget = `getProfile: async () => {
    try {
      const response = await axiosInstance.get("/api/v1/users/me");
      return response.data;
    } catch (err) {
      console.warn("[instructorApi] GET /api/v1/users/me failed:", err);
      throw err;
    }
  },`;

  if (instApi.includes(instTarget)) {
    instApi = instApi.replace(instTarget, instTarget + '\n\n' + instProfileMethods);
    fs.writeFileSync(instApiPath, instApi, 'utf8');
    console.log('instructorApi.js updated successfully!');
  } else {
    console.error('Target not found in instructorApi.js');
  }
} else {
  console.log('instructorApi.js already has uploadCoverPhoto');
}

