package com.example.cuisine.data.local;

import java.util.ArrayList;
import java.util.List;

import com.example.cuisine.data.local.entity.Cook;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.util.DistanceUtils;

/**
 * Jeu de données de démonstration (FICTIF) : cuisiniers de Casablanca avec leur localisation,
 * et leurs plats. Source unique utilisée par Room (cuisine.db) et par le DatabaseHelper SQLite direct.
 * Les coordonnées sont celles des quartiers (approximatives), pas d'adresses réelles.
 */
public final class SeedData {
    private SeedData() {}

    /** Centre de Casablanca : sert à calculer la distance initiale affichée dans le catalogue. */
    public static final double REF_LAT = 33.5731, REF_LNG = -7.5898;

    public static final class CookSeed {
        public final long id; public final String name, specialty, area, bio;
        public final double lat, lng; public final float rating; public final int years; public final boolean delivery;
        CookSeed(long id, String name, String specialty, String area, double lat, double lng,
                 float rating, int years, boolean delivery, String bio) {
            this.id = id; this.name = name; this.specialty = specialty; this.area = area;
            this.lat = lat; this.lng = lng; this.rating = rating; this.years = years;
            this.delivery = delivery; this.bio = bio;
        }
    }

    public static final class DishSeed {
        public final long id, cookId; public final String name, category, photo, description;
        public final double price; public final float rating;
        DishSeed(long id, long cookId, String name, double price, String category, float rating,
                 String photo, String description) {
            this.id = id; this.cookId = cookId; this.name = name; this.price = price;
            this.category = category; this.rating = rating; this.photo = photo; this.description = description;
        }
    }

    public static final List<CookSeed> COOKS = new ArrayList<>();
    public static final List<DishSeed> DISHES = new ArrayList<>();

    private static void cook(long id, String name, String specialty, String area, double lat, double lng,
                             float rating, int years, boolean delivery, String bio) {
        COOKS.add(new CookSeed(id, name, specialty, area, lat, lng, rating, years, delivery, bio));
    }

    private static long next = 1;
    private static void dish(long cookId, String name, double price, String cat, float rating,
                             String photo, String desc) {
        DISHES.add(new DishSeed(next++, cookId, name, price, cat, rating, photo, desc));
    }

    static {
        // id, nom, spécialité, quartier, latitude, longitude, note, années d'expérience, livraison, présentation
        cook(1, "Amina", "Couscous et tajines", "Maârif", 33.5883, -7.6325, 4.8f, 12, true,
                "Cuisine familiale de Casablanca, semoule roulée à la main chaque vendredi.");
        cook(2, "Sami", "Entrées et pâtisseries traditionnelles", "Habous", 33.5817, -7.6103, 4.6f, 8, true,
                "Briks, briouates et gâteaux au miel préparés le matin même.");
        cook(3, "Karim", "Cuisine du marché et grillades", "Oasis", 33.5560, -7.6385, 4.5f, 6, false,
                "Légumes de saison achetés au marché, grillades au charbon.");
        cook(4, "Lina", "Pâtisserie maison", "Anfa", 33.5906, -7.6637, 4.9f, 10, true,
                "Gâteaux, tartes et douceurs marocaines sur commande.");
        cook(5, "Fatima Zahra", "Plats traditionnels de fête", "Derb Sultan", 33.5740, -7.6010, 4.9f, 25, false,
                "Rfissa, tanjia et seffa comme à la maison.");
        cook(6, "Youssef", "Poissons et fruits de mer", "Ain Diab", 33.5945, -7.6760, 4.4f, 9, true,
                "Poisson du jour acheté au port, chermoula maison.");
        cook(7, "Salma", "Pastillas", "Roches Noires", 33.5970, -7.5800, 4.7f, 7, true,
                "Pastillas feuilletées au poulet, aux fruits de mer ou aux amandes.");
        cook(8, "Mehdi", "Viandes grillées et mijotées", "Ain Sebaâ", 33.6090, -7.5340, 4.5f, 11, true,
                "Méchoui, merguez et tajines de viande.");
        cook(9, "Nadia", "Cuisine française maison", "Sidi Maârouf", 33.5210, -7.6420, 4.3f, 5, true,
                "Gratins, quiches et tartes comme en France.");

        // cuisinier, nom, prix, catégorie, note, photo (res/drawable-nodpi), description
        dish(1, "Couscous au poulet", 14.5, "PLAT", 4.7f, "dish_couscous", "Semoule roulée à la main, poulet fermier et légumes de saison.");
        dish(1, "Tajine d'agneau aux pruneaux", 16.0, "PLAT", 4.9f, "dish_tajine", "Agneau mijoté, pruneaux et amandes.");
        dish(1, "Tajine de poulet aux olives", 12.0, "PLAT", 4.6f, "dish_tajine", "Poulet fermier, olives violettes et citron confit.");
        dish(1, "Salade marocaine", 4.5, "ENTREE", 4.4f, "dish_salade", "Tomates, concombres, oignons et coriandre.");

        dish(2, "Brik à l'œuf", 4.0, "ENTREE", 4.5f, "dish_brik", "Feuille croustillante, œuf coulant, thon et persil.");
        dish(2, "Briouates au fromage", 5.0, "ENTREE", 4.6f, "dish_brik", "Triangles dorés au fromage frais et aux herbes.");
        dish(2, "Harira maison", 3.5, "ENTREE", 4.7f, "dish_salade", "Soupe de tomates, lentilles et pois chiches.");
        dish(2, "Cornes de gazelle", 6.0, "DESSERT", 4.8f, "dish_gateau_cerise", "Pâte d'amande parfumée à la fleur d'oranger.");
        dish(2, "Chebakia", 5.5, "DESSERT", 4.5f, "dish_gateau_cerise", "Pâtisserie frite au miel et au sésame.");

        dish(3, "Gratin de légumes", 9.0, "PLAT", 4.4f, "dish_gratin", "Légumes du marché, béchamel maison.");
        dish(3, "Salade fraîcheur", 7.0, "ENTREE", 4.3f, "dish_salade", "Salade de saison, tomates, olives.");
        dish(3, "Couscous aux sept légumes", 11.0, "PLAT", 4.5f, "dish_couscous", "Couscous végétarien, bouillon parfumé.");
        dish(3, "Zaalouk", 4.0, "ENTREE", 4.4f, "dish_salade", "Caviar d'aubergines à la tomate et au cumin.");
        dish(3, "Brochettes de kefta", 10.0, "PLAT", 4.6f, "dish_tajine", "Viande hachée épicée grillée au charbon.");

        dish(4, "Gâteau à la cerise", 6.5, "DESSERT", 4.8f, "dish_gateau_cerise", "Gâteau moelleux, cerises et crème.");
        dish(4, "Pastilla au lait", 6.0, "DESSERT", 4.9f, "dish_gateau_cerise", "Feuilles croustillantes, crème légère et amandes.");
        dish(4, "Msemen au miel", 3.5, "DESSERT", 4.6f, "dish_brik", "Crêpe feuilletée servie avec miel et beurre.");
        dish(4, "Sellou", 5.0, "DESSERT", 4.7f, "dish_gateau_cerise", "Mélange de sésame, amandes et miel.");
        dish(4, "Tarte aux amandes", 6.0, "DESSERT", 4.7f, "dish_gateau_cerise", "Pâte sablée et crème d'amande.");

        dish(5, "Rfissa", 13.0, "PLAT", 4.9f, "dish_couscous", "Poulet, lentilles et msemen effiloché, au fenugrec.");
        dish(5, "Tanjia de Marrakech", 15.0, "PLAT", 4.8f, "dish_tajine", "Viande confite lentement avec épices et citron.");
        dish(5, "Bissara", 3.0, "ENTREE", 4.5f, "dish_salade", "Soupe de fèves à l'huile d'olive et au cumin.");
        dish(5, "Seffa medfouna", 12.0, "PLAT", 4.8f, "dish_couscous", "Vermicelles sucrés-salés, poulet caché dessous.");

        dish(6, "Poisson à la chermoula", 15.0, "PLAT", 4.5f, "dish_tajine", "Poisson du jour mariné aux herbes et épices.");
        dish(6, "Tajine de sardines", 10.0, "PLAT", 4.4f, "dish_tajine", "Boulettes de sardines, tomates et poivrons.");
        dish(6, "Calamars frits", 9.0, "ENTREE", 4.3f, "dish_brik", "Calamars croustillants et sauce citronnée.");
        dish(6, "Soupe de poisson", 6.0, "ENTREE", 4.4f, "dish_salade", "Soupe parfumée au safran.");

        dish(7, "Pastilla au poulet", 12.0, "PLAT", 4.8f, "dish_brik", "Poulet, amandes et cannelle sous feuille croustillante.");
        dish(7, "Pastilla aux fruits de mer", 14.0, "PLAT", 4.6f, "dish_brik", "Crevettes, calamars et vermicelles de riz.");
        dish(7, "Briouates aux amandes", 5.0, "DESSERT", 4.7f, "dish_gateau_cerise", "Triangles d'amandes trempés dans le miel.");

        dish(8, "Méchoui d'agneau", 17.0, "PLAT", 4.7f, "dish_tajine", "Épaule d'agneau rôtie lentement, épices douces.");
        dish(8, "Merguez grillées", 8.0, "PLAT", 4.4f, "dish_tajine", "Merguez maison grillées, harissa à part.");
        dish(8, "Tajine de kefta aux œufs", 10.0, "PLAT", 4.5f, "dish_tajine", "Boulettes dans une sauce tomate relevée, œufs pochés.");

        dish(9, "Lasagnes maison", 11.0, "PLAT", 4.4f, "dish_gratin", "Béchamel, sauce bolognaise et fromage gratiné.");
        dish(9, "Quiche lorraine", 7.0, "ENTREE", 4.3f, "dish_gratin", "Lardons, œufs et crème sur pâte brisée.");
        dish(9, "Tarte Tatin", 6.0, "DESSERT", 4.5f, "dish_gateau_cerise", "Pommes caramélisées renversées.");
        dish(9, "Poulet rôti aux herbes", 12.0, "PLAT", 4.4f, "dish_tajine", "Poulet fermier rôti, thym et ail.");
    }

    // -------- Conversion vers les entités Room --------

    public static List<Cook> cooks() {
        List<Cook> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (CookSeed s : COOKS) {
            Cook c = new Cook();
            c.id = s.id; c.name = s.name; c.bio = s.bio; c.specialty = s.specialty;
            c.area = s.area; c.city = "Casablanca"; c.latitude = s.lat; c.longitude = s.lng;
            c.rating = s.rating; c.yearsExperience = s.years; c.delivery = s.delivery; c.updatedAt = now;
            list.add(c);
        }
        return list;
    }

    /** Plats : placés à l'adresse (quartier) de leur cuisinier ; photo = image du dossier res/drawable-nodpi. */
    public static List<Dish> dishes(String packageName) {
        List<Dish> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (DishSeed s : DISHES) {
            CookSeed ck = COOKS.get((int) s.cookId - 1);
            Dish d = new Dish();
            d.id = s.id; d.cookId = ck.id; d.cookName = ck.name; d.cookArea = ck.area;
            d.name = s.name; d.description = s.description; d.price = s.price;
            d.category = s.category; d.rating = s.rating;
            d.latitude = ck.lat; d.longitude = ck.lng;
            d.distanceKm = DistanceUtils.distanceKm(REF_LAT, REF_LNG, ck.lat, ck.lng);
            d.photoUrl = "android.resource://" + packageName + "/drawable/" + s.photo;
            d.updatedAt = now;
            list.add(d);
        }
        return list;
    }
}
