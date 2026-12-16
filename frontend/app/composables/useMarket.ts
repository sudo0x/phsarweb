import { designs, family } from "~/designs";
import type { Design, Offer } from "~/types";
export function useMarket() {
  const locale = useCookie<"km" | "en">("locale", { default: () => "km" });
  const t = (km: string, en: string) => (locale.value === "km" ? km : en);
  const category = (d: Design) =>
    ({
      cafe: t("ហាងកាហ្វេ", "Café"),
      restaurant: t("ភោជនីយដ្ឋាន", "Restaurant"),
      fashion: t("ហាងអនឡាញ", "Online store"),
      wedding: t("អាពាហ៍ពិពាហ៍", "Wedding"),
      company: t("ក្រុមហ៊ុន", "Company"),
      portfolio: t("ស្នាដៃ", "Portfolio"),
    })[family(d)];
  const title = (d: Design) => designs[d][0];
  const features = (d: Design) =>
    d === "WEDDING"
      ? t("ធៀបអញ្ជើញ · ទីតាំង · យើងជួយកែជូន", "Invitation · Map · Managed for you")
      : {
          cafe: t(
            "ម៉ឺនុយឌីជីថល · កែតម្លៃដោយខ្លួនឯង",
            "Digital menu · Edit prices yourself",
          ),
          restaurant: t(
            "ម៉ឺនុយ · កន្ត្រក · គ្រប់គ្រងការបញ្ជាទិញ",
            "Menu · Cart · Manage orders",
          ),
          fashion: t(
            "កាតាឡុក · កន្ត្រក · គ្រប់គ្រងស្តុក",
            "Catalog · Cart · Inventory",
          ),
          wedding: t(
            "ធៀបអញ្ជើញ · កម្មវិធី · កែដោយខ្លួនឯង",
            "Invitation · Schedule · Edit it yourself",
          ),
          company: t(
            "អំពីយើង · សេវាកម្ម · ទំនាក់ទំនង",
            "Company profile · Services · Contact",
          ),
          portfolio: t(
            "ស្នាដៃ · ព័ត៌មានលម្អិត · ទំនាក់ទំនង",
            "Project gallery · Captions · Contact",
          ),
        }[family(d)];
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
