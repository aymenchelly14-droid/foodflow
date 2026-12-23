package com.foodflow.backend.controller;

import com.foodflow.backend.dto.ImagePlatResponse;
import com.foodflow.backend.service.ImagePlatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/gerant/plats")
public class GestionImagesController {

    private final ImagePlatService imagePlatService;

    public GestionImagesController(ImagePlatService imagePlatService) {
        this.imagePlatService = imagePlatService;
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImagePlatResponse televerser(@PathVariable("id") Long id,
                                        @RequestParam("fichier") MultipartFile fichier) {
        return imagePlatService.enregistrer(id, fichier);
    }
}
