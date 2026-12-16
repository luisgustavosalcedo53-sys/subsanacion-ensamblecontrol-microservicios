package pe.edu.portal.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;

@ControllerAdvice
public class PortalErrors {
  @ExceptionHandler(RestClientException.class)
  public String error(RestClientException e, Model m, HttpServletResponse response) {
    int status = 503;
    String mensaje = "Un servicio de la planta no está disponible. Inténtalo nuevamente.";
    if (e instanceof RestClientResponseException r) {
      status = r.getStatusCode().value();
      if (status < 500) {
        try {
          var json =
              new com.fasterxml.jackson.databind.ObjectMapper()
                  .readTree(r.getResponseBodyAsString());
          mensaje =
              json.path("error").asText("Los datos o el estado de la operación no son válidos");
        } catch (Exception ignored) {
          mensaje = "Revisa los datos de la solicitud";
        }
      }
    }
    response.setStatus(status);
    m.addAttribute("codigo", status);
    m.addAttribute("mensaje", mensaje);
    return "fallo";
  }

  @ExceptionHandler(
      org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
  public String datos(Exception e, Model m, HttpServletResponse r) {
    r.setStatus(400);
    m.addAttribute("codigo", 400);
    m.addAttribute("mensaje", "Revisa los valores numéricos de la solicitud");
    return "fallo";
  }
}
