package dev.ghostbyte.nowandagain.domain

import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.idea_backup_photos
import dev.ghostbyte.nowandagain.generated.resources.idea_call_parents
import dev.ghostbyte.nowandagain.generated.resources.idea_catch_up_friend
import dev.ghostbyte.nowandagain.generated.resources.idea_category_health
import dev.ghostbyte.nowandagain.generated.resources.idea_category_home
import dev.ghostbyte.nowandagain.generated.resources.idea_category_maintenance
import dev.ghostbyte.nowandagain.generated.resources.idea_category_social
import dev.ghostbyte.nowandagain.generated.resources.idea_category_tech
import dev.ghostbyte.nowandagain.generated.resources.idea_change_bedsheets
import dev.ghostbyte.nowandagain.generated.resources.idea_check_bike
import dev.ghostbyte.nowandagain.generated.resources.idea_check_car_fluids
import dev.ghostbyte.nowandagain.generated.resources.idea_check_smoke_detectors
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_bathroom
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_dishwasher
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_keyboard
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_oven
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_phone
import dev.ghostbyte.nowandagain.generated.resources.idea_deep_clean_fridge
import dev.ghostbyte.nowandagain.generated.resources.idea_descale_coffee
import dev.ghostbyte.nowandagain.generated.resources.idea_flip_mattress
import dev.ghostbyte.nowandagain.generated.resources.idea_go_for_workout
import dev.ghostbyte.nowandagain.generated.resources.idea_haircut
import dev.ghostbyte.nowandagain.generated.resources.idea_nature_walk
import dev.ghostbyte.nowandagain.generated.resources.idea_organize_game_night
import dev.ghostbyte.nowandagain.generated.resources.idea_plan_date_night
import dev.ghostbyte.nowandagain.generated.resources.idea_reach_out_old_friend
import dev.ghostbyte.nowandagain.generated.resources.idea_replace_toothbrush
import dev.ghostbyte.nowandagain.generated.resources.idea_review_subscriptions
import dev.ghostbyte.nowandagain.generated.resources.idea_screen_free_evening
import dev.ghostbyte.nowandagain.generated.resources.idea_stretch_mobility
import dev.ghostbyte.nowandagain.generated.resources.idea_vacuum_car
import dev.ghostbyte.nowandagain.generated.resources.idea_vacuum_floors
import dev.ghostbyte.nowandagain.generated.resources.idea_wash_car
import dev.ghostbyte.nowandagain.generated.resources.idea_wash_windows
import dev.ghostbyte.nowandagain.generated.resources.idea_water_plants
import org.jetbrains.compose.resources.StringResource

enum class IdeaCategory(val titleRes: StringResource) {
    Home(Res.string.idea_category_home),
    Social(Res.string.idea_category_social),
    Health(Res.string.idea_category_health),
    Maintenance(Res.string.idea_category_maintenance),
    Tech(Res.string.idea_category_tech),
}

data class TaskIdea(
    val nameRes: StringResource,
    val defaultIntervalDays: Int,
    val category: IdeaCategory,
)

object TaskIdeas {
    val all: List<TaskIdea> = listOf(
        // Home
        TaskIdea(Res.string.idea_water_plants, 4, IdeaCategory.Home),
        TaskIdea(Res.string.idea_vacuum_floors, 7, IdeaCategory.Home),
        TaskIdea(Res.string.idea_clean_bathroom, 7, IdeaCategory.Home),
        TaskIdea(Res.string.idea_change_bedsheets, 14, IdeaCategory.Home),
        TaskIdea(Res.string.idea_descale_coffee, 30, IdeaCategory.Home),
        TaskIdea(Res.string.idea_deep_clean_fridge, 30, IdeaCategory.Home),
        TaskIdea(Res.string.idea_clean_dishwasher, 30, IdeaCategory.Home),
        TaskIdea(Res.string.idea_clean_oven, 60, IdeaCategory.Home),
        TaskIdea(Res.string.idea_wash_windows, 90, IdeaCategory.Home),
        TaskIdea(Res.string.idea_flip_mattress, 180, IdeaCategory.Home),

        // Social
        TaskIdea(Res.string.idea_call_parents, 7, IdeaCategory.Social),
        TaskIdea(Res.string.idea_catch_up_friend, 14, IdeaCategory.Social),
        TaskIdea(Res.string.idea_plan_date_night, 14, IdeaCategory.Social),
        TaskIdea(Res.string.idea_reach_out_old_friend, 30, IdeaCategory.Social),
        TaskIdea(Res.string.idea_organize_game_night, 30, IdeaCategory.Social),

        // Health
        TaskIdea(Res.string.idea_stretch_mobility, 2, IdeaCategory.Health),
        TaskIdea(Res.string.idea_go_for_workout, 3, IdeaCategory.Health),
        TaskIdea(Res.string.idea_nature_walk, 7, IdeaCategory.Health),
        TaskIdea(Res.string.idea_screen_free_evening, 7, IdeaCategory.Health),
        TaskIdea(Res.string.idea_haircut, 40, IdeaCategory.Health),
        TaskIdea(Res.string.idea_replace_toothbrush, 90, IdeaCategory.Health),

        // Maintenance
        TaskIdea(Res.string.idea_check_bike, 14, IdeaCategory.Maintenance),
        TaskIdea(Res.string.idea_wash_car, 21, IdeaCategory.Maintenance),
        TaskIdea(Res.string.idea_check_car_fluids, 30, IdeaCategory.Maintenance),
        TaskIdea(Res.string.idea_vacuum_car, 30, IdeaCategory.Maintenance),

        // Tech & Admin
        TaskIdea(Res.string.idea_clean_phone, 7, IdeaCategory.Tech),
        TaskIdea(Res.string.idea_clean_keyboard, 14, IdeaCategory.Tech),
        TaskIdea(Res.string.idea_backup_photos, 30, IdeaCategory.Tech),
        TaskIdea(Res.string.idea_review_subscriptions, 30, IdeaCategory.Tech),
        TaskIdea(Res.string.idea_check_smoke_detectors, 180, IdeaCategory.Tech),
    )

    fun getByCategory(category: IdeaCategory): List<TaskIdea> =
        all.filter { idea -> idea.category == category }
}
