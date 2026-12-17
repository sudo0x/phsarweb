package com.sphaweb.catalog;

import static com.sphaweb.catalog.Catalog.*;

import java.util.List;

/** Editorial demo data only. Customer-owned sites start with empty menus and sections. */
final class DesignSamples {
  private static String photo(String key) {
    return "/images/" + key + ".jpg";
  }

  private static Section section(String title, String text, String key) {
    return new Section(title, text, photo(key));
  }

  private static Product special(Product product) {
    return new Product(
        product.id(), product.name(), product.category(), product.price(), product.image(),
        product.available(), product.stock(), null, true);
  }

  private static Content menu(
      String name,
      String intro,
      String place,
      String time,
      String color,
      String key,
      Product... products) {
    return new Content(
        name, intro, place, time, "", color, photo(key), null, List.of(products), List.of());
  }

  private static Content profile(
      String name,
      String intro,
      String place,
      String time,
      String color,
      String key,
      Section... sections) {
    return new Content(
        name, intro, place, time, "", color, photo(key), null, List.of(), List.of(sections));
  }

  static Content forDesign(Catalog design) {
    return switch (design) {
      case LOTUS ->
          menu(
              "Lotus",
              "An evening of seasonal Khmer dining.",
              "Riverside, Phnom Penh",
              "Tue – Sun · 5–11 PM",
              "#dab477",
              "dinner",
              item("Chef’s tasting plate", "Dinner", "24", "chef"),
              item("Pan-roasted salmon", "Dinner", "19", "fish"),
              item("Dark chocolate gâteau", "Dessert", "7", "cake"));
      case KROCH ->
          menu(
              "Kroch!",
              "Hot noodles. Big bowls. Extra chilli.",
              "Russian Market, Phnom Penh",
              "10 AM – 10 PM",
              "#c93118",
              "noodle",
              item("Chilli noodle bowl", "Bowls", "5", "noodle"),
              item("Prawn pad thai", "Wok", "6", "wok"),
              item("Egg fried rice", "Wok", "4", "bowl"));
      case GARDEN ->
          menu(
              "Banyan",
              "Brunch beneath the trees, all day long.",
              "Wat Bo, Siem Reap",
              "Daily · 7 AM – 4 PM",
              "#315341",
              "garden",
              item("Harvest bowl", "Greens", "6.50", "garden"),
              item("Sunrise toast", "Brunch", "4.50", "avocado"),
              item("Garden pesto", "Brunch", "7", "pasta"));
      case DRIP ->
          menu(
              "Batch 07",
              "Small batches roasted in Phnom Penh.",
              "Tuol Tom Pong",
              "Mon – Sat · 7 AM – 5 PM",
              "#1a43ba",
              "beans",
              item("Single origin pour over", "Filter", "3", "coffee"),
              item("Iced brown sugar latte", "Espresso", "3.50", "iced"),
              item("Flat white", "Espresso", "2.75", "brew"));
      case CRUMB ->
          menu(
              "នំប៉័ង",
              "នំដុតថ្មីរាល់ព្រឹក។ កុម្ម៉ង់ទុក រួចមកយកនៅហាង។\n"
                  + "យើងចាប់ផ្តើមពីឡតូចមួយនៅផ្ទះ។ ល្ងាចនីមួយៗ យើងច្របាច់ម្សៅ រួចទុកឱ្យឡើងពេញមួយយប់។ "
                  + "ព្រឹកឡើង ក្លិននំប៉័ងក្តៅៗសាយពេញផ្លូវនៅទួលទំពូង។",
              "ទួលទំពូង ភ្នំពេញ",
              "៦ ព្រឹក – ៥ ល្ងាច",
              "#a32d19",
              "pastry",
              special(item("នំប៉័ងស្រូវសាលី", "នំប៉័ង", "3.50", "pastry")),
              item("នំសូកូឡា", "នំផ្អែម", "3", "cake"),
              item("ដូណាត់", "នំផ្អែម", "1.50", "donut"));
      case LAKE ->
          profile(
              "ផ្ទះមាត់បឹង",
              "សម្រាកនៅមាត់បឹង ជិះទូកពេលព្រឹក និងមើលថ្ងៃលិចពីរានហាល។\n"
                  + "អាហារពេលព្រឹក\nរានហាលឯកជន\nកង់សម្រាប់ភ្ញៀវ\nអ៊ីនធឺណិតឥតខ្សែ",
              "មណ្ឌលគិរី កម្ពុជា",
              "ចូលស្នាក់នៅម៉ោង ២ រសៀល",
              "#165449",
              "river",
              section("ផ្ទះលំហែ", "សម្រាប់ភ្ញៀវបួននាក់ រួមទាំងអាហារពេលព្រឹក។", "villa"),
              section("បន្ទប់ទទួលភ្ញៀវ", "អានសៀវភៅ និងញ៉ាំតែនៅពេលរសៀល។", "room"),
              section("ដំណើរតាមបឹង", "ទាក់ទងយើងមុនមួយថ្ងៃ ដើម្បីរៀបចំទូកនៅម៉ោង ៦ ព្រឹក។", "river"));
      case CLOUD ->
          menu(
              "Sugarcloud",
              "Little treats for a very good day.",
              "BKK1, Phnom Penh",
              "8 AM – 6 PM",
              "#9d3046",
              "pink",
              item("Confetti cupcake", "Bakes", "2.50", "pink"),
              item("Sprinkle ring", "Bakes", "2", "donut"),
              item("Iced latte", "Drinks", "3", "iced"));
      case NOIR ->
          menu(
              "Élan",
              "Light layers for the city and the coast.",
              "Bassac Lane, Phnom Penh",
              "11 AM – 8 PM",
              "#642e29",
              "dress",
              item("Linen wrap dress", "Resort", "45", "dress"),
              item("Sand trench", "Outerwear", "79", "coat"),
              item("Cotton tee", "Essentials", "16", "shirt"));
      case DROP ->
          menu(
              "Offbeat",
              "Street essentials for life on the move.",
              "Toul Kork, Phnom Penh",
              "Open daily · 10 AM – 9 PM",
              "#dbff39",
              "shoe",
              item("Velocity red", "Running", "89", "shoe"),
              item("Retro low", "Lifestyle", "65", "kicks"),
              item("Sand runner", "Lifestyle", "72", "trainer"));
      case SILK ->
          profile(
              "Sokha & Lina",
              "With our families, we invite you to share our wedding day.",
              "Siem Reap, Cambodia",
              "14 February 2027",
              "#923a50",
              "silk",
              section("4 PM · Ceremony", "Join us in the garden for the exchange of vows.", "ring"),
              section(
                  "6 PM · Reception", "Dinner, music and dancing in the courtyard.", "flowers"));
      case STONE ->
          profile(
              "Atelier 38",
              "Architecture shaped by climate and craft.",
              "Phnom Penh, Cambodia",
              "Mon – Fri · 9 AM – 5 PM",
              "#984523",
              "stone",
              section("Courtyard House", "A family home built around a sheltered pool.", "villa"),
              section("The reading room", "A quiet interior in oak, linen and plaster.", "room"),
              section(
                  "North office", "Steel and glass partitions share the morning light.", "studio"));
      case PULSE ->
          profile(
              "Relay",
              "A digital studio for growing businesses.",
              "Phnom Penh, Cambodia",
              "Mon – Fri · 9 AM – 6 PM",
              "#3247e6",
              "pulse",
              section(
                  "Strategy", "We interview your customers and map their buying journey.", "work"),
              section("Identity", "Brand systems for packaging, stores and screens.", "design"),
              section("Digital products", "From the first prototype to the online store.", "ink"));
      case LENS ->
          profile(
              "Soriya Kim",
              "Travel and landscape photographer.",
              "Based in Cambodia",
              "Available for commissions",
              "#f4bf81",
              "lens",
              section("After the rain", "A quiet morning above the forest.", "lens"),
              section("Still water", "A cabin at the edge of an alpine lake.", "river"),
              section("Red canyon", "The final minutes of daylight.", "shore"));
      case INK ->
          profile(
              "Vann Studio",
              "Independent designer working across print, identity and web.",
              "Phnom Penh",
              "Open for projects",
              "#fc5729",
              "design",
              section("Fieldwork", "Colour research and print production.", "design"),
              section("Form Goods", "Visual identity and reusable packaging.", "print"),
              section("Studio Index", "Art direction for a digital archive.", "ink"));
      default -> throw new IllegalArgumentException("No sample for " + design);
    };
  }
}
