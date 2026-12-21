rootProject.name = "Mani"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        // First, and filtered: an error from any repository in front of it (Central answers GitHub
        // runners 429) fails the plugin lookup as "was not found", with no status code, though the
        // plugin is right here. See sborka's docs/migration.md.
        // Gradle-плагин viddik: на портале плагинов его нет, как и общих соглашений сборки.
        // Здесь это пишется руками: `pluginManagement` вычисляется до того, как применён хоть один
        // settings-плагин, — включая тот, который через него же и достают.
        //
        // С фильтром, которого не было: без него репозиторий участвует в резолве КАЖДОГО плагина,
        // то есть его спрашивают про координаты, которых он никогда не держал, — а в день, когда
        // хост недоступен, Gradle его отключает и роняет плагины, которых там и не было.
        maven("https://reposilite.kotlin.website/snapshots") {
            name = "wip-snapshots"
            content {
                // Обе группы: sborka и библиотеки портфеля под `io.github.youndie`, а версии,
                // выложенные до переезда, остались под старой и резолвятся как прежде.
                includeGroupByRegex("io\\.github\\.youndie.*")
                includeGroupByRegex("ru\\.workinprogress.*")
            }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Откуда берутся зависимости: google() и mavenCentral() со своими групповыми фильтрами и
    // reposilite `/snapshots` — те же три, что этот файл объявлял сам, только фильтр на последнем
    // теперь есть. Ниже остаётся то, что принадлежит этому репозиторию.
    id("io.github.youndie.sborka.settings") version "0.5.0.155"
}

dependencyResolutionManagement {
    repositories {
        // Desktop target has to add this repo.
        // Содержимое ограничено: репозиторий бывает недоступен, и без фильтра Gradle идёт в него
        // за **любой** новой зависимостью, отключает по сетевой ошибке и роняет резолв целиком.
        maven("https://jogamp.org/deployment/maven") {
            content { includeGroupByRegex("org\\.jogamp.*") }
        }
        // Релизная линия того же reposilite: соглашения объявляют только `/snapshots`, а viddik и
        // соседние библиотеки лежат и здесь. Фильтр по той же причине, что у jogamp выше.
        // ОБЕ группы, и вторая — та, ради которой строка правится. Портфель переезжает с
        // `ru.workinprogress` на `io.github.youndie`: первую держат уже выложенные версии, вторая
        // нужна следующим. Фильтр только по старой выглядит рабочим ровно до первого бампа и
        // приезжает как «артефакта нет», а не как «репозиторий его не отдаёт».
        maven("https://reposilite.kotlin.website/releases") {
            name = "wip-releases"
            mavenContent { includeGroupByRegex("(ru\\.workinprogress|io\\.github\\.youndie).*") }
        }
    }
}

include(":composeApp")
include(":androidApp")
include(":iosApp")
include(":server")
include(":server-common")
include(":server-native")
include(":shared")
include(":baselineprofile")
