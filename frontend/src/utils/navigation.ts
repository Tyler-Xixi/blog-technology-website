import type { Router } from 'vue-router';

export const getStoredCurrentUserId = (): string | null => {
  const userInfoStr = localStorage.getItem('userInfo');
  if (userInfoStr) {
    try {
      const userInfo = JSON.parse(userInfoStr);
      const userId = userInfo.userId ?? userInfo.id;
      if (userId !== undefined && userId !== null && userId !== '') {
        return String(userId);
      }
    } catch (error) {
      console.error('Failed to parse userInfo:', error);
    }
  }

  return localStorage.getItem('userId');
};

export const goToUserProfile = (router: Router, userId: string | number) => {
  const normalizedUserId = String(userId);
  if (getStoredCurrentUserId() === normalizedUserId) {
    router.push({ name: 'UserProfile' });
    return;
  }

  router.push({ name: 'OtherUserProfile', params: { userId: normalizedUserId } });
};

export const goToArticle = (router: Router, articleId: string | number) => {
  router.push({ name: 'DetailBlog', params: { articleId: String(articleId) } });
};

export const goToFile = (router: Router, fileId: string | number) => {
  router.push({ name: 'DetailFile', params: { fileId: String(fileId) } });
};
