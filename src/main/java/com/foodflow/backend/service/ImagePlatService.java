package com.foodflow.backend.service;

import com.foodflow.backend.domain.Plat;
import com.foodflow.backend.dto.ImagePlatResponse;
import com.foodflow.backend.exception.ApiException;
import com.foodflow.backend.repository.PlatRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Gère les photos des plats (BF-02) : type réel vérifié, taille limitée, nom aléatoire. */
@Service
public class ImagePlatService {

    private static final long TAILLE_MAX = 5L * 1024 * 1024;

    private final PlatRepository platRepository;
    private final Path dossier;

    public ImagePlatService(PlatRepository platRepository,
                            @Value("${foodflow.upload.dossier}") String dossier) {
        this.platRepository = platRepository;
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    @Transactional
    public ImagePlatResponse enregistrer(Long platId, MultipartFile fichier) {
        Plat plat = platRepository.findById(platId)
                .orElseThrow(() -> ApiException.introuvable("Plat introuvable."));

        if (fichier.isEmpty()) {
            throw ApiException.regle("Le fichier est vide.");
        }
        if (fichier.getSize() > TAILLE_MAX) {
            throw ApiException.regle("L'image ne doit pas dépasser 5 Mo.");
        }

        String extension = detecterExtension(fichier);
        if (extension == null) {
            throw ApiException.regle("Format accepté : JPEG, PNG ou WebP.");
        }

        String nouveauNom = UUID.randomUUID() + extension;
        String ancienNom = plat.getImageNom();

        try {
            Files.createDirectories(dossier);
            try (InputStream flux = fichier.getInputStream()) {
                Files.copy(flux, dossier.resolve(nouveauNom), StandardCopyOption.REPLACE_EXISTING);
            }
            // Suppression de l'ancienne photo pour ne pas laisser de fichiers inutiles
            if (ancienNom != null) {
                Files.deleteIfExists(dossier.resolve(ancienNom));
            }
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Enregistrement de l'image impossible.");
        }

        plat.changerImage(nouveauNom);
        return new ImagePlatResponse(plat.getId(), "/images/plats/" + nouveauNom);
    }

    /** Détecte le type réel à partir des premiers octets, sans faire confiance au nom du fichier. */
    private String detecterExtension(MultipartFile fichier) {
        byte[] debut = new byte[12];
        int lus;
        try (InputStream flux = fichier.getInputStream()) {
            lus = flux.readNBytes(debut, 0, debut.length);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Lecture du fichier impossible.");
        }

        // JPEG : commence par FF D8 FF
        if (lus >= 3 && (debut[0] & 0xFF) == 0xFF && (debut[1] & 0xFF) == 0xD8 && (debut[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        // PNG : commence par 89 50 4E 47
        if (lus >= 4 && (debut[0] & 0xFF) == 0x89 && debut[1] == 'P' && debut[2] == 'N' && debut[3] == 'G') {
            return ".png";
        }
        // WebP : "RIFF" au début et "WEBP" à l'octet 8
        if (lus >= 12 && debut[0] == 'R' && debut[1] == 'I' && debut[2] == 'F' && debut[3] == 'F'
                && debut[8] == 'W' && debut[9] == 'E' && debut[10] == 'B' && debut[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}
