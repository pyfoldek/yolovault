<p align="center"><img src="docs/icon.svg" width="120" alt="YoloVault"></p>

<h1 align="center">YoloVault</h1>

<p align="center">Менеджер паролей для Bitwarden и Vaultwarden<br>с поиском слабых паролей</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 10+">
  <a href="https://github.com/bitwarden/android"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-Bitwarden-6750A4?style=for-the-badge" alt="основа: Bitwarden"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-GPL--3.0-4F378B?style=for-the-badge" alt="лицензия: GPL-3.0">
</p>

<p align="center"><a href="https://yolo.pyfold.org"><b>Скачать APK</b></a></p>

<p align="center">
  <img src="docs/screens/vault-dark.png" width="19%" alt="Тёмная тема">
  <img src="docs/screens/vault-light.png" width="19%" alt="Светлая тема">
  <img src="docs/screens/vault-green-amoled.png" width="19%" alt="AMOLED">
  <img src="docs/screens/settings.png" width="19%" alt="Настройки">
  <img src="docs/screens/health.png" width="19%" alt="Проверка паролей">
</p>

Шифрование, синхронизация и автозаполнение взяты из [bitwarden/android](https://github.com/bitwarden/android) без изменений.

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
