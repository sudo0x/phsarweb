import type { Design, Offer } from "~/types";
export function useMarket() {
  const locale = useCookie<"km" | "en">("locale", { default: () => "km" });
  const t = (km: string, en: string) => (locale.value === "km" ? km : en);
  const category = (d: Design) =>
    ({
      CAFE: t("ហាងកាហ្វេ", "Café"),
      WEDDING: t("អាពាហ៍ពិពាហ៍", "Wedding"),
      SHOP: t("ហាងអនឡាញ", "Online store"),
    })[d];
  const title = (d: Design) =>
    ({ CAFE: "Moka Café", WEDDING: "Amour", SHOP: "Forma Studio" })[d];
  const features = (d: Design) =>
    ({
      CAFE: t(
        "ម៉ឺនុយឌីជីថល · កែតម្លៃដោយខ្លួនឯង",
        "Digital menu · Edit prices yourself",
      ),
      WEDDING: t(
        "ធៀបអញ្ជើញ · ទីតាំង · យើងជួយកែជូន",
        "Invitation · Map · Managed for you",
      ),
      SHOP: t(
        "កាតាឡុក · កន្ត្រក · គ្រប់គ្រងការបញ្ជាទិញ",
        "Catalog · Cart · Manage orders",
      ),
    })[d];
  return { t, locale, category, title, features };
}
export function useCatalog() {
  return useFetch<Offer[]>("/api/public/catalog", { key: "catalog" });
}
export async function mutate<T = void>(
  url: string,
  body?: object,
  method: "POST" | "PUT" | "DELETE" = "POST",
) {
  const { csrf } = await $fetch<{ csrf: string }>("/api/session");
  return $fetch<T>(url, {
    method,
    body,
    headers: { "X-CSRF-TOKEN": csrf },
    retry: 0,
  });
}
export function useTask() {
  const busy = ref(false),
    error = ref("");
  const { t } = useMarket();
  async function run(fn: () => Promise<void>) {
    if (busy.value) return;
    busy.value = true;
    error.value = "";
    try {
      await fn();
    } catch (e: any) {
      error.value =
        e.statusCode === 409
          ? t(
              "ទិន្នន័យបានផ្លាស់ប្ដូរ ឬឈ្មោះស្ទួន។ សូមពិនិត្យម្តងទៀត។",
              "Duplicate address, payment reference or outdated information. Check your details or reload.",
            )
          : e.statusCode === 401
            ? t("សូមចូលគណនីម្តងទៀត", "Check your login and sign in again.")
            : t(
                "មិនអាចរក្សាទុកបានទេ។ សូមពិនិត្យព័ត៌មាន។",
                "Request failed. Please check your details and connection.",
              );
    } finally {
      busy.value = false;
    }
  }
  return { busy, error, run };
}
