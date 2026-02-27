package org.example.test.junit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SauceDemoJUnitTest {

    private WebDriver driver;
    private WebDriverWait wait;
    
    private final String[] productosAAgregar = {
            "Sauce Labs Backpack",
            "Sauce Labs Bike Light",
            "Sauce Labs Bolt T-Shirt",
            "Sauce Labs Fleece Jacket"
    };

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @ParameterizedTest(name = "Prueba de flujo con el usuario: {0}")
    @ValueSource(strings = {
            "standard_user",
            "locked_out_user",
            "problem_user",
            "performance_glitch_user",
            "error_user",
            "visual_user"
    })
    @DisplayName("Validación de carrito para todos los usuarios")
    public void testAgregarAlCarrito(String usuario) {
        System.out.println("\n==================================================");
        System.out.println("Iniciando prueba con: " + usuario);

        driver.get("https://www.saucedemo.com/");
        
        driver.findElement(By.id("user-name")).sendKeys(usuario);
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        if (usuario.equals("locked_out_user")) {
            WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h3[data-test='error']")));
            Assertions.assertTrue(errorMsg.getText().contains("locked out"), "El mensaje de error no es el esperado.");
            System.out.println("✅ Usuario bloqueado detectado correctamente. Prueba terminada con éxito.");
            return; 
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));
        System.out.println("✅ Login exitoso.");
        
        int productosAgregados = 0;
        for (String producto : productosAAgregar) {
            try {
                String xpath = String.format("//div[text()='%s']/ancestor::div[@class='inventory_item']", producto);
                WebElement contenedor = driver.findElement(By.xpath(xpath));

                String precio = contenedor.findElement(By.className("inventory_item_price")).getText();
                contenedor.findElement(By.tagName("button")).click();

                System.out.println("🛒 Agregado: " + producto + " | Precio: " + precio);
                productosAgregados++;
            } catch (Exception e) {
                System.out.println("⚠️ BUG DETECTADO: No se pudo agregar el producto: " + producto);
            }
        }
        
        try {
            WebElement badge = driver.findElement(By.className("shopping_cart_badge"));
            String cantidadEnCarrito = badge.getText();
            System.out.println("📦 Artículos en el carrito según el icono: " + cantidadEnCarrito);

            if (usuario.equals("standard_user") || usuario.equals("performance_glitch_user")) {
                Assertions.assertEquals("4", cantidadEnCarrito, "El carrito no tiene 4 artículos.");
            } else {
                System.out.println("⚠️ Nota: El usuario " + usuario + " tiene bugs intencionales en la página. Cantidad final: " + cantidadEnCarrito);
            }
        } catch (Exception e) {
            System.out.println("⚠️ BUG DETECTADO: No se encontró el icono del carrito o está vacío.");
            if (usuario.equals("standard_user")) {
                Assertions.fail("El carrito falló para el usuario estándar.");
            }
        }
        System.out.println("==================================================");
    }
}