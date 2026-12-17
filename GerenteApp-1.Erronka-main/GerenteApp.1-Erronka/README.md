# SUA - Login JavaFX (MVC)

Estructura:
- `model/`      → `ApiClient` (acceso a la API) y `LoginResult`
- `view/`       → `login.fxml`, `welcome.fxml` (+ `style.css`, `logo.jpg` en resources)
- `controller/` → `LoginController`, `WelcomeController`, `Navigator` (cambio de vista)
- `App.java`    → punto de entrada

IntelliJ: File > Open > carpeta `sua-login` (detecta el pom.xml) > esperar a que Maven descargue > ejecutar `App.main()`
o desde terminal: `mvn javafx:run`.
API: editar `ApiClient.BASE_URL`, `LOGIN_PATH` y `PASS_FIELD` (en `model/ApiClient.java`).
