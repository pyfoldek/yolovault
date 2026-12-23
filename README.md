# YoloVault

Менеджер паролей для Android в стиле [Yologram](https://github.com/pyfoldek/yologram). Работает с Vaultwarden и Bitwarden.

Форк [bitwarden/android](https://github.com/bitwarden/android). Шифрование, синхронизация и автозаполнение взяты оттуда без изменений.

<img src="docs/screens/vault-dark.png" width="19%"> <img src="docs/screens/vault-light.png" width="19%"> <img src="docs/screens/vault-green-amoled.png" width="19%"> <img src="docs/screens/settings.png" width="19%"> <img src="docs/screens/health.png" width="19%">

## Что добавлено

- **Material You:** 12 цветов и свой оттенок, скругление от 30 до 160 %, три высоты строк, AMOLED-чёрный, отдельные карточки
- **Проверка паролей:** слабые, повторяющиеся и старые пароли, сайты без HTTPS. Считается на устройстве
- **Поиск утечек:** только по кнопке, через Have I Been Pwned. Уходят первые 5 символов хеша пароля
- **Заблокировать всё:** кнопка в настройках и плитка в шторке блокируют все аккаунты и очищают буфер обмена
- **Блокировка экраном вниз:** положи телефон на экран при открытом приложении
- **Копирование долгим нажатием** на логин в списке
- **Буквенные аватары** рисуются на устройстве

## Приватность

- Без Firebase, Crashlytics и Google Play Billing: собирается вариант F-Droid
- Значки сайтов по умолчанию выключены, чтобы сервер значков не узнавал список твоих сайтов
- Буфер обмена по умолчанию очищается через 30 секунд
- Снимки экрана в релизной сборке по умолчанию запрещены

Без Firebase нет push-синхронизации: изменения с других устройств приходят при обычной синхронизации.

## Свой сервер

На экране входа выбери «Собственный хостинг» и укажи адрес своего Vaultwarden.

## Сборка

GitHub Actions собирает APK и запускает тесты при каждом push в `main`. Релизный APK там не подписан: ключ хранится только у автора, подпись ставит `scripts/sign-release.sh`.

Для локальной сборки нужен токен GitHub с правом `read:packages`: Bitwarden SDK лежит в GitHub Packages.

```bash
GITHUB_TOKEN=... ./gradlew :app:assembleFdroidDebug
```

## Лицензия

GPL-3.0, см. [LICENSE.txt](LICENSE.txt). Неофициальный клиент, с Bitwarden, Inc. не связан. Bitwarden является товарным знаком Bitwarden, Inc.
