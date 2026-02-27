package org.example.test.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class testSe {

    public static void main(String[] args) {

        String[] usuarios = {
                "standard_user",
                "locked_out_user",
                "problem_user",
                "performance_glitch_user",
                "error_user",
                "visual_user"
        };

        String[] productosAAgregar = {
                "Sauce Labs Backpack",
                "Sauce Labs Bike Light",
                "Sauce Labs Bolt T-Shirt",
                "Sauce Labs Fleece Jacket"
        };

        for (String usuario : usuarios) {
            System.out.println("\n==================================================");
            System.out.println("Iniciando prueba con el usuario: " + usuario);
            System.out.println("==================================================");

            WebDriver driver = new ChromeDriver();
            driver.manage().window().maximize();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            try {
                driver.get("https://www.saucedemo.com/");

                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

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
                        System.out.println("⚠️ No se pudo agregar el producto: " + producto + " (Típico en problem_user o error_user)");
                    }
                }

                WebElement badge = driver.findElement(By.className("shopping_cart_badge"));
                System.out.println("📦 Artículos en el carrito según el icono: " + badge.getText());

            } catch (Exception e) {
                System.out.println("❌ Error crítico en el flujo. Es posible que el usuario esté bloqueado o la página falló.");
                try {
                    String errorLogin = driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
                    System.out.println("Mensaje en pantalla: " + errorLogin);
                } catch (Exception ex) {
                    System.out.println("No se encontró mensaje de error claro.");
                }
            } finally {
                System.out.println("Cerrando navegador para " + usuario + "...");
                driver.quit();
            }
        }
    }
}