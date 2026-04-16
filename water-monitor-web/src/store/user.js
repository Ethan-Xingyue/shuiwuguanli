import { defineStore } from 'pinia';
import { ref } from 'vue';
import { loginApi, logoutApi } from '../api/auth';
import { getUserProfile } from '../api/system';

function persistSession(token, profile) {
  localStorage.setItem('wm_token', token);
  localStorage.setItem('wm_user', JSON.stringify(profile));
  localStorage.setItem('wm_role', profile.role || '');
}

function clearSession() {
  localStorage.removeItem('wm_token');
  localStorage.removeItem('wm_user');
  localStorage.removeItem('wm_role');
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('wm_token') || '');
  const profile = ref(
    JSON.parse(localStorage.getItem('wm_user') || '{"username":"","name":"","role":"","roleLabel":""}'),
  );

  async function login({ username, password }) {
    const data = await loginApi({ username, password });
    token.value = data.token || '';
    profile.value = {
      username: data.profile?.username || username,
      name: data.profile?.name || username,
      role: data.profile?.role || '',
      roleLabel: data.profile?.roleLabel || '',
    };
    persistSession(token.value, profile.value);
    return {
      success: true,
      message: '登录成功',
    };
  }

  async function refreshProfile() {
    if (!token.value) {
      return;
    }
    const data = await getUserProfile();
    profile.value = {
      username: data.username,
      name: data.name,
      role: data.role,
      roleLabel: data.roleLabel,
    };
    persistSession(token.value, profile.value);
  }

  async function logout() {
    try {
      if (token.value) {
        await logoutApi();
      }
    } catch (_error) {
      // Ignore network/logout failures and clear local session.
    } finally {
      token.value = '';
      profile.value = {
        username: '',
        name: '',
        role: '',
        roleLabel: '',
      };
      clearSession();
    }
  }

  return {
    token,
    profile,
    login,
    logout,
    refreshProfile,
  };
});
