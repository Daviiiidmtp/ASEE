package org.openapitools.api;

import org.openapitools.model.ArtistaResumeResponse;
import org.openapitools.model.EliminarFestival200Response;
import org.openapitools.model.Festival;
import org.openapitools.model.FestivalRequest;
import org.openapitools.model.GetCalendario200ResponseInner;
import org.openapitools.model.GetHorarios200Response;
import org.openapitools.model.GetServicios200Response;
import org.springframework.lang.Nullable;
import org.openapitools.model.ObtenerProveedoresDelEvento200ResponseInner;
import org.openapitools.model.Pase;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.NativeWebRequest;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import jakarta.annotation.Generated;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
@Controller
@RequestMapping("${openapi.aPIDelMicroservicioDeEventos.base-path:/api}")
public class FestivalesApiController implements FestivalesApi {

    private final NativeWebRequest request;

    @Autowired
    public FestivalesApiController(NativeWebRequest request) {
        this.request = request;
    }

    @Override
    public Optional<NativeWebRequest> getRequest() {
        return Optional.ofNullable(request);
    }

}
