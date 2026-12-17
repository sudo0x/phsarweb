export const useSessionStore = defineStore("session", () => {
  const username = ref("");
  const staff = computed(() => username.value === "staff");
  async function load() {
    username.value = (
      await $fetch<{ username: string }>("/api/session")
    ).username;
  }
  async function login(user: string, password: string) {
    await mutate(
      "/api/login",
      new URLSearchParams({ username: user, password }),
    );
    await load();
  }
  async function logout() {
    await mutate("/api/logout");
    username.value = "";
    try {
      for (const key of Object.keys(sessionStorage))
        if (key.startsWith("phsar:builder:")) sessionStorage.removeItem(key);
    } catch {
      // Storage may be disabled.
    }
  }
  return { username, staff, load, login, logout };
});
