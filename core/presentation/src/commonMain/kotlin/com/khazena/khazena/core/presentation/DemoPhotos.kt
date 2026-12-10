package com.khazena.khazena.core.presentation

import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.demo_cat_automotive
import khazena.core.presentation.generated.resources.demo_cat_beauty
import khazena.core.presentation.generated.resources.demo_cat_electronics
import khazena.core.presentation.generated.resources.demo_cat_entertainment
import khazena.core.presentation.generated.resources.demo_cat_fashion
import khazena.core.presentation.generated.resources.demo_cat_food
import khazena.core.presentation.generated.resources.demo_cat_markets
import khazena.core.presentation.generated.resources.demo_cat_services
import khazena.core.presentation.generated.resources.demo_dish_kebab_platter
import khazena.core.presentation.generated.resources.demo_dish_kunafa
import khazena.core.presentation.generated.resources.demo_dish_lentil_soup
import khazena.core.presentation.generated.resources.demo_dish_mixed_grill
import khazena.core.presentation.generated.resources.demo_logo_azmar
import khazena.core.presentation.generated.resources.demo_photo_azmar
import khazena.core.presentation.generated.resources.demo_photo_bazaar
import khazena.core.presentation.generated.resources.demo_photo_goizha
import khazena.core.presentation.generated.resources.demo_photo_kebab
import khazena.core.presentation.generated.resources.demo_photo_lavender
import khazena.core.presentation.generated.resources.demo_photo_naz
import khazena.core.presentation.generated.resources.demo_photo_shifa
import khazena.core.presentation.generated.resources.demo_photo_shirin
import org.jetbrains.compose.resources.DrawableResource

// shortcut: place photos, logos and category art are bundled and looked up by key, shared by every feature that shows places;
// switch to Coil URLs when places come from the API.
private val demoPhotos = mapOf(
    "photo_azmar" to Res.drawable.demo_photo_azmar,
    "photo_lavender" to Res.drawable.demo_photo_lavender,
    "photo_goizha" to Res.drawable.demo_photo_goizha,
    "photo_naz" to Res.drawable.demo_photo_naz,
    "photo_shirin" to Res.drawable.demo_photo_shirin,
    "photo_bazaar" to Res.drawable.demo_photo_bazaar,
    "photo_shifa" to Res.drawable.demo_photo_shifa,
    "photo_kebab" to Res.drawable.demo_photo_kebab,
    "dish_kebab_platter" to Res.drawable.demo_dish_kebab_platter,
    "dish_kunafa" to Res.drawable.demo_dish_kunafa,
    "dish_lentil_soup" to Res.drawable.demo_dish_lentil_soup,
    "dish_mixed_grill" to Res.drawable.demo_dish_mixed_grill,
    "logo_azmar" to Res.drawable.demo_logo_azmar,
    "cat_automotive" to Res.drawable.demo_cat_automotive,
    "cat_beauty" to Res.drawable.demo_cat_beauty,
    "cat_electronics" to Res.drawable.demo_cat_electronics,
    "cat_entertainment" to Res.drawable.demo_cat_entertainment,
    "cat_fashion" to Res.drawable.demo_cat_fashion,
    "cat_food" to Res.drawable.demo_cat_food,
    "cat_markets" to Res.drawable.demo_cat_markets,
    "cat_services" to Res.drawable.demo_cat_services,
)

fun demoPhoto(key: String): DrawableResource? = demoPhotos[key]
