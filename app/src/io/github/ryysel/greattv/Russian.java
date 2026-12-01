package io.github.ryysel.greattv;

/** Local Russian translation, keyed by the upstream English copy. */
final class Russian {
    private Russian() {}
    static final String[] TABS = {"Обзор", "Фильмы", "Сериалы"};
    static final String[] PERIODS = {"ЭТИМ УТРОМ", "СЕГОДНЯ ДНЁМ", "СЕГОДНЯ ВЕЧЕРОМ"};

    static String plural(int n, String one, String few, String many) {
        int a = Math.abs(n) % 100, b = a % 10;
        return a >= 11 && a <= 14 ? many : b == 1 ? one : b >= 2 && b <= 4 ? few : many;
    }

    static String text(String english) {
        switch (english) {
            case "Live TV": return "Телеканалы";
            case "All Apps": return "Все приложения";
            case "Settings": return "Настройки";
            case "Home Settings": return "Настройки экрана";
            case "TV Settings": return "Настройки ТВ";
            case "HDMI Inputs": return "Входы HDMI";
            case "Inputs": return "Входы";
            case "Shortcuts": return "Ярлыки";
            case "Weather": return "Погода";
            case "No weather data right now.": return "Данные о погоде пока недоступны.";
            case "Sunrise ": return "Восход ";
            case "Sunset ": return "Закат ";
            case "Crypto": return "Криптовалюты";
            case "24h change": return "Изменение за сутки";
            case "For You": return "Для вас";
            case "Couldn't open ": return "Не удалось открыть: ";
            case " of ": return " из ";
            case ", tab ": return ", вкладка ";
            case " of 3": return " из 3";
            case "Dollar": return "Доллар";
            case "Series": return "Сериал";
            case "prices from ": return "курсы от ";
            case "Starting…": return "Запуск…";
            case "Original": return "Штатный экран";
            case "Home Screen, ": return "Главный экран, ";
            case "Screensaver, preview": return "Заставка, просмотр";
            case "no ads, with the new screensaver": return "без рекламы, с новой заставкой";
            case "the TV's factory home screen": return "заводской главный экран телевизора";
            case ". In use": return ". Используется";
            case " of 2": return " из 2";
            case "Your TV's home screen and screensaver": return "Главный экран и заставка телевизора";
            case "Home Screen": return "Главный экран";
            case "Screensaver": return "Заставка";
            case "Preview": return "Просмотр";
            case "On the TV: tick “Always allow” and press OK.": return "На ТВ выберите «Всегда разрешать» и нажмите OK.";
            case "RECOMMENDATIONS": return "РЕКОМЕНДАЦИИ";
            case "No TMDB key: see the README (config.properties).": return "Для рекомендаций нужен ключ TMDB (config.properties).";
            case "Error: ": return "Ошибка: ";
            case "Fetching titles…": return "Загрузка рекомендаций…";
            case "This product uses the TMDB API but is not endorsed or certified by TMDB.": return "Используется API TMDB. Продукт не одобрен и не сертифицирован TMDB.";
            case "COMPARISON": return "СРАВНЕНИЕ";
            case "Home button": return "Кнопка «Домой»";
            case "Free memory": return "Свободная память";
            case "Home screen memory": return "Память главного экрана";
            case "NOTICES": return "УВЕДОМЛЕНИЯ";
            case "None yet.": return "Пока нет.";
            case "No ads, with the new screensaver": return "Без рекламы, с новой заставкой";
            case "The TV's factory home screen": return "Заводской главный экран телевизора";
            case "Switching takes a few seconds; the screen blinks while it measures.": return "Переключение займёт несколько секунд; при замерах экран может мигать.";
            case "now": return "сейчас";
            case "Measuring the original home screen…": return "Замер штатного экрана…";
            case "Switching the home screen and screensaver…": return "Переключение экрана и заставки…";
            case "Android didn't accept the new home screen": return "Android не разрешил сменить главный экран";
            case "Turning off apps (": return "Отключение приложений (";
            case "Measuring GreatTV…": return "Замер GreatTV…";
            case "Couldn't turn on GreatTV: ": return "Не удалось включить GreatTV: ";
            case "Turning the apps back on…": return "Восстановление приложений…";
            case "Turning apps back on (": return "Восстановление приложений (";
            case "Restoring the original home screen…": return "Возврат штатного экрана…";
            case "Original mode: the factory home screen, screensaver and apps are back.": return "Восстановлены штатный экран, заставка и приложения.";
            case "the original home screen": return "штатный главный экран";
            case "Original mode, but I couldn't turn back on: ": return "Штатный режим, но не удалось восстановить: ";
            case "Couldn't go back to the original: ": return "Не удалось вернуть штатный экран: ";
            case "GreatTV's home screen crashed 3 times in a row; I switched back to the original one.": return "После трёх сбоев GreatTV восстановлен штатный экран.";
            case "the home screen": return "главный экран";
            case "the screensaver": return "заставку";
            case "Couldn't check GreatTV: ": return "Не удалось проверить GreatTV: ";
            case "The TV update turned back on ": return "Обновление ТВ снова включило: ";
            case "Turned off what was missing: ": return "Дополнительно отключено: ";
            case "The TV was updated; GreatTV is still on.": return "Телевизор обновлён; GreatTV продолжает работать.";
            case "Connecting…": return "Подключение…";
            case "Accept “Allow USB debugging?” on the TV (tick “Always allow”).": return "Разрешите отладку на ТВ (пункт «Всегда разрешать»).";
            case "GreatTV's home screen ran into a problem.\nGoing back to the TV's original home screen…": return "Сбой GreatTV.\nВозврат штатного главного экрана…";
            case "the TV's first setup saved the Wi-Fi, and turning it off would erase those networks. "
                    + "In Settings → Network & Internet, forget the network and connect again (networks out of range don't "
                    + "show there: Claude Code can remove them from your computer), then try once more.":
                return "Штатное приложение сохранило Wi-Fi. Его отключение удалит сохранённые сети. Переключение остановлено.";
            case "Language": return "Язык";
            case "Temperature": return "Температура";
            case "Theme": return "Тема";
            case "Automatic": return "Автоматически";
            case "Light": return "Светлая";
            case "Dark": return "Тёмная";
            case "Weather widget": return "Виджет погоды";
            case "City": return "Город";
            case "Room": return "Комната";
            case "Room name": return "Название комнаты";
            case "Open home screen": return "Открыть главный экран";
            case "Choose home screen": return "Выбрать главный экран";
            case "Choose screensaver": return "Выбрать заставку";
            case "Unavailable on this TV": return "Эта настройка недоступна на телевизоре";
            case "Searching…": return "Поиск…";
            case "Type the city's name": return "Введите название города";
            case "Search": return "Найти";
            case "Cancel": return "Отмена";
            case "No city with that name.": return "Город с таким названием не найден.";
            case "Couldn't search now: ": return "Поиск недоступен: ";
            case "Quotes widget": return "Виджет курсов";
            case "On": return "Вкл.";
            case "Off": return "Выкл.";
            case "Shelf": return "Панель приложений";
            case "on the shelf, place ": return "на панели, позиция ";
            case "not on the shelf": return "не на панели";
            case "Remote Buttons": return "Кнопки пульта";
            case "Netflix button": return "Кнопка Netflix";
            case "YouTube button": return "Кнопка YouTube";
            case "Prime Video button": return "Кнопка Prime Video";
            case "TCL Channel button": return "Кнопка TCL Channel";
            case "Nothing": return "Ничего";
            case "Not installed": return "Не установлено";
            case ", selected": return ", выбрано";
            case "OK or the arrows change the value.": return "OK или стрелки меняют значение.";
            case "OK picks, Back cancels.": return "OK — выбрать, «Назад» — отменить.";
            case "Disney and Globoplay: the TV itself controls those buttons.": return "Кнопками Disney и Globoplay управляет сам телевизор.";
            case "These are the TCL remote's buttons: on this TV, the buttons work as they always did.": return "Эти настройки для пультов TCL. На вашем ТВ кнопки работают как обычно.";
            case "Action": return "Боевик";
            case "Adventure": return "Приключения";
            case "Animation": return "Анимация";
            case "Comedy": return "Комедия";
            case "Crime": return "Криминал";
            case "Documentary": return "Документальный";
            case "Drama": return "Драма";
            case "Family": return "Семейный";
            case "Fantasy": return "Фэнтези";
            case "History": return "Исторический";
            case "Horror": return "Ужасы";
            case "Music": return "Музыка";
            case "Mystery": return "Детектив";
            case "Romance": return "Мелодрама";
            case "Science Fiction": return "Фантастика";
            case "TV Movie": return "Телефильм";
            case "Thriller": return "Триллер";
            case "War": return "Военный";
            case "Western": return "Вестерн";
            case "Action & Adventure": return "Боевик и приключения";
            case "Kids": return "Детский";
            case "News": return "Новости";
            case "Reality": return "Реалити-шоу";
            case "Sci-Fi & Fantasy": return "Фантастика и фэнтези";
            case "Soap": return "Мыльная опера";
            case "Talk": return "Ток-шоу";
            case "War & Politics": return "Война и политика";
            default:
                if (english.startsWith("GreatTV is on: new home screen and screensaver, "))
                    return "GreatTV включён: новый экран и заставка, отключено приложений: "
                            + english.substring("GreatTV is on: new home screen and screensaver, ".length()).replace(" apps turned off.", ".");
                if (english.startsWith("On · "))
                    return "Вкл. · " + english.substring(5).replace(" titles from the TV's apps, 3 new ones every hour.", " рекомендаций из приложений ТВ, 3 новые каждый час.");
                if (english.startsWith("OK adds or removes (up to "))
                    return "OK — добавить или убрать (до " + english.substring("OK adds or removes (up to ".length()).replace("). ← → change the order.", "). ← → меняют порядок.");
                if (english.endsWith(" min ago")) return english.substring(0, english.length() - 8) + " мин назад";
                if (english.endsWith(" h ago")) return english.substring(0, english.length() - 6) + " ч назад";
                if (english.endsWith(" days ago")) return english.substring(0, english.length() - 9) + " дн. назад";
                return english;
        }
    }
}
