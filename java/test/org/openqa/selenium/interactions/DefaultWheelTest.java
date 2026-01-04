// Licensed to the Software Freedom Conservancy (SFC) under one
// or more contributor license agreements.  See the NOTICE file
// distributed with this work for additional information
// regarding copyright ownership.  The SFC licenses this file
// to you under the Apache License, Version 2.0 (the
// "License"); you may not use this file except in compliance
// with the License.  You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.

package org.openqa.selenium.interactions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.testing.JupiterTestBase;

/** Tests operations that involve scroll wheel. */
class DefaultWheelTest extends JupiterTestBase {

  private Actions getBuilder(WebDriver driver) {
    return new Actions(driver);
  }

  @Test
  void shouldScrollToElement() {
    driver.get(
        appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame_out_of_view.html"));
    WebElement iframe = driver.findElement(By.tagName("iframe"));

    assertNotInViewport(iframe);

    getBuilder(driver).scrollToElement(iframe).perform();

    assertInViewport(iframe);
  }

  @Test
  void shouldScrollFromElementByGivenAmount() {
    driver.get(
        appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame_out_of_view.html"));
    WebElement iframe = driver.findElement(By.tagName("iframe"));
    WheelInput.ScrollOrigin scrollOrigin = WheelInput.ScrollOrigin.fromElement(iframe);

    getBuilder(driver).scrollFromOrigin(scrollOrigin, 0, 200).perform();

    driver.switchTo().frame(iframe);
    WebElement checkbox = driver.findElement(By.name("scroll_checkbox"));
    assertInViewport(checkbox);
  }

  @Test
  void shouldScrollFromElementByGivenAmountWithOffset() {
    driver.get(
        appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame_out_of_view.html"));
    WebElement footer = driver.findElement(By.tagName("footer"));
    WheelInput.ScrollOrigin scrollOrigin = WheelInput.ScrollOrigin.fromElement(footer, 0, -50);

    getBuilder(driver).scrollFromOrigin(scrollOrigin, 0, 200).perform();

    WebElement iframe = driver.findElement(By.tagName("iframe"));
    driver.switchTo().frame(iframe);
    WebElement checkbox = driver.findElement(By.name("scroll_checkbox"));
    assertInViewport(checkbox);
  }

  @Test
  void throwErrorWhenElementOriginIsOutOfViewport() {
    assertThatThrownBy(
            () -> {
              driver.get(
                  appServer.whereIs(
                      "scrolling_tests/frame_with_nested_scrolling_frame_out_of_view.html"));
              WebElement footer = driver.findElement(By.tagName("footer"));
              WheelInput.ScrollOrigin scrollOrigin =
                  WheelInput.ScrollOrigin.fromElement(footer, 0, 50);

              getBuilder(driver).scrollFromOrigin(scrollOrigin, 0, 200).perform();
            })
        .isInstanceOf(MoveTargetOutOfBoundsException.class)
        .hasMessageContaining("move target out of bounds");
  }

  @Test
  void shouldScrollFromViewportByGivenAmount() {
    driver.get(
        appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame_out_of_view.html"));
    WebElement footer = driver.findElement(By.tagName("footer"));
    int deltaY = footer.getRect().y;

    getBuilder(driver).scrollByAmount(0, deltaY).perform();

    assertInViewport(footer);
  }

  @Test
  void shouldScrollFromViewportByGivenAmountFromOrigin() {
    driver.get(appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame.html"));
    WheelInput.ScrollOrigin scrollOrigin = WheelInput.ScrollOrigin.fromViewport(10, 10);

    getBuilder(driver).scrollFromOrigin(scrollOrigin, 0, 200).perform();

    WebElement iframe = driver.findElement(By.tagName("iframe"));
    driver.switchTo().frame(iframe);
    WebElement checkbox = driver.findElement(By.name("scroll_checkbox"));
    assertInViewport(checkbox);
  }

  @Test
  void throwErrorWhenOriginOffsetIsOutOfViewport() {
    assertThatThrownBy(
            () -> {
              driver.get(
                  appServer.whereIs("scrolling_tests/frame_with_nested_scrolling_frame.html"));
              WheelInput.ScrollOrigin scrollOrigin = WheelInput.ScrollOrigin.fromViewport(-10, -10);

              getBuilder(driver).scrollFromOrigin(scrollOrigin, 0, 200).perform();
            })
        .isInstanceOf(MoveTargetOutOfBoundsException.class)
        .hasMessageContaining("move target out of bounds");
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> viewportInfo(WebElement element) {
    String script =
        "const r = arguments[0].getBoundingClientRect();"
            + "const vw = window.innerWidth, vh = window.innerHeight;"
            + "const inViewport = r.bottom > 0 && r.right > 0 && r.top < vh && r.left < vw;"
            + "const neededX = r.left < 0 ? r.left : (r.right > vw ? r.right - vw : 0);"
            + "const neededY = r.top < 0 ? r.top : (r.bottom > vh ? r.bottom - vh : 0);"
            + "return {"
            + "  inViewport, "
            + "  rectTop: r.top, rectRight: r.right, rectBottom: r.bottom, rectLeft: r.left, "
            + "  viewportWidth: vw, viewportHeight: vh, "
            + "  scrollX: window.pageXOffset, scrollY: window.pageYOffset, "
            + "  neededX, neededY"
            + "};";
    return (Map<String, Object>) ((JavascriptExecutor) driver).executeScript(script, element);
  }

  private void assertInViewport(WebElement element) {
    Map<String, Object> info = viewportInfo(element);
    assertThat((Boolean) info.get("inViewport"))
        .withFailMessage("Element not in viewport: %s", info)
        .isTrue();
  }

  private void assertNotInViewport(WebElement element) {
    Map<String, Object> info = viewportInfo(element);
    assertThat((Boolean) info.get("inViewport"))
        .withFailMessage("Element unexpectedly in viewport: %s", info)
        .isFalse();
  }
}
