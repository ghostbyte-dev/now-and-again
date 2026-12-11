package dev.ghostbyte.nowandagain.domain

import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.idea_backup_photos
import dev.ghostbyte.nowandagain.generated.resources.idea_call_parents
import dev.ghostbyte.nowandagain.generated.resources.idea_catch_up_friend
import dev.ghostbyte.nowandagain.generated.resources.idea_change_bedsheets
import dev.ghostbyte.nowandagain.generated.resources.idea_check_bike
import dev.ghostbyte.nowandagain.generated.resources.idea_check_car_fluids
import dev.ghostbyte.nowandagain.generated.resources.idea_check_smoke_detectors
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_bathroom
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_dishwasher
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_keyboard
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_oven
import dev.ghostbyte.nowandagain.generated.resources.idea_clean_phone
import dev.ghostbyte.nowandagain.generated.resources.idea_cook_nice_meal
import dev.ghostbyte.nowandagain.generated.resources.idea_deep_clean_fridge
import dev.ghostbyte.nowandagain.generated.resources.idea_descale_coffee
import dev.ghostbyte.nowandagain.generated.resources.idea_enjoy_hobby
import dev.ghostbyte.nowandagain.generated.resources.idea_flip_mattress
import dev.ghostbyte.nowandagain.generated.resources.idea_go_for_workout
import dev.ghostbyte.nowandagain.generated.resources.idea_haircut
import dev.ghostbyte.nowandagain.generated.resources.idea_journal_thoughts
import dev.ghostbyte.nowandagain.generated.resources.idea_learn_something_new
import dev.ghostbyte.nowandagain.generated.resources.idea_listen_podcast
import dev.ghostbyte.nowandagain.generated.resources.idea_meet_for_coffee
import dev.ghostbyte.nowandagain.generated.resources.idea_nature_walk
import dev.ghostbyte.nowandagain.generated.resources.idea_organize_game_night
import dev.ghostbyte.nowandagain.generated.resources.idea_read_pages
import dev.ghostbyte.nowandagain.generated.resources.idea_replace_toothbrush
import dev.ghostbyte.nowandagain.generated.resources.idea_review_subscriptions
import dev.ghostbyte.nowandagain.generated.resources.idea_screen_free_evening
import dev.ghostbyte.nowandagain.generated.resources.idea_stretch_mobility
import dev.ghostbyte.nowandagain.generated.resources.idea_take_time_self
import dev.ghostbyte.nowandagain.generated.resources.idea_try_new_recipe
import dev.ghostbyte.nowandagain.generated.resources.idea_vacuum_car
import dev.ghostbyte.nowandagain.generated.resources.idea_vacuum_floors
import dev.ghostbyte.nowandagain.generated.resources.idea_wash_car
import dev.ghostbyte.nowandagain.generated.resources.idea_wash_windows
import dev.ghostbyte.nowandagain.generated.resources.idea_water_plants
import org.jetbrains.compose.resources.StringResource

data class TaskIdea(
    val nameRes: StringResource,
    val defaultIntervalDays: Int,
)

object TaskIdeas {
    val all: List<TaskIdea> = listOf(
        TaskIdea(Res.string.idea_call_parents, 7),
        TaskIdea(Res.string.idea_read_pages, 2),
        TaskIdea(Res.string.idea_catch_up_friend, 5),
        TaskIdea(Res.string.idea_listen_podcast, 3),
        TaskIdea(Res.string.idea_water_plants, 4),
        TaskIdea(Res.string.idea_go_for_workout, 3),
        TaskIdea(Res.string.idea_take_time_self, 2),
        TaskIdea(Res.string.idea_change_bedsheets, 14),
        TaskIdea(Res.string.idea_meet_for_coffee, 14),
        TaskIdea(Res.string.idea_cook_nice_meal, 7),
        TaskIdea(Res.string.idea_try_new_recipe, 14),
        TaskIdea(Res.string.idea_nature_walk, 7),
        TaskIdea(Res.string.idea_journal_thoughts, 2),
        TaskIdea(Res.string.idea_descale_coffee, 30),
        TaskIdea(Res.string.idea_screen_free_evening, 7),
        TaskIdea(Res.string.idea_organize_game_night, 30),
        TaskIdea(Res.string.idea_enjoy_hobby, 3),
        TaskIdea(Res.string.idea_learn_something_new, 7),
        TaskIdea(Res.string.idea_clean_bathroom, 7),
        TaskIdea(Res.string.idea_clean_phone, 7),
        TaskIdea(Res.string.idea_vacuum_floors, 7),
        TaskIdea(Res.string.idea_deep_clean_fridge, 30),
        TaskIdea(Res.string.idea_clean_dishwasher, 30),
        TaskIdea(Res.string.idea_stretch_mobility, 2),
        TaskIdea(Res.string.idea_haircut, 40),
        TaskIdea(Res.string.idea_replace_toothbrush, 90),
        TaskIdea(Res.string.idea_clean_keyboard, 14),
        TaskIdea(Res.string.idea_backup_photos, 30),
        TaskIdea(Res.string.idea_clean_oven, 60),
        TaskIdea(Res.string.idea_wash_windows, 90),
        TaskIdea(Res.string.idea_flip_mattress, 180),
        TaskIdea(Res.string.idea_check_bike, 14),
        TaskIdea(Res.string.idea_wash_car, 21),
        TaskIdea(Res.string.idea_check_car_fluids, 30),
        TaskIdea(Res.string.idea_vacuum_car, 30),
        TaskIdea(Res.string.idea_review_subscriptions, 30),
        TaskIdea(Res.string.idea_check_smoke_detectors, 180),
    )
}
