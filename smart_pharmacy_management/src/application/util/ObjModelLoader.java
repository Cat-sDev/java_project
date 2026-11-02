package application.util;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ObjModelLoader {

    private ObjModelLoader() {}

    public static Group load(URL resource, Map<String, PhongMaterial> materials) throws IOException {
        Objects.requireNonNull(resource, "resource");

        List<float[]> points = new ArrayList<>();
        Map<String, List<int[]>> trianglesParMateriau = new LinkedHashMap<>();
        String materiauCourant = "default";

        try (BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                ligne = ligne.trim();
                if (ligne.isEmpty() || ligne.startsWith("#")) {
                    continue;
                }

                String[] morceaux = ligne.split("\\s+");
                switch (morceaux[0]) {
                    case "v" -> {
                        if (morceaux.length >= 4) {
                            points.add(new float[]{
                                    Float.parseFloat(morceaux[1]),
                                    Float.parseFloat(morceaux[2]),
                                    Float.parseFloat(morceaux[3])
                            });
                        }
                    }
                    case "usemtl" -> {
                        if (morceaux.length >= 2) {
                            materiauCourant = morceaux[1];
                        }
                    }
                    case "f" -> {
                        if (morceaux.length < 4) {
                            continue;
                        }
                        int[] indices = new int[morceaux.length - 1];
                        for (int i = 1; i < morceaux.length; i++) {
                            indices[i - 1] = indiceSommet(morceaux[i], points.size());
                        }
                        List<int[]> triangles = trianglesParMateriau.computeIfAbsent(
                                materiauCourant, cle -> new ArrayList<>());
                        for (int i = 1; i < indices.length - 1; i++) {
                            triangles.add(new int[]{indices[0], indices[i], indices[i + 1]});
                        }
                    }
                    default -> {
                    }
                }
            }
        }

        if (trianglesParMateriau.isEmpty()) {
            throw new IOException("Le modèle OBJ ne contient aucun triangle.");
        }

        PhongMaterial materiauParDefaut = new PhongMaterial(Color.web("#cbd5e1"));
        Group modele = new Group();
        for (Map.Entry<String, List<int[]>> entree : trianglesParMateriau.entrySet()) {
            PhongMaterial materiau = materials == null
                    ? materiauParDefaut
                    : materials.getOrDefault(entree.getKey(), materiauParDefaut);
            modele.getChildren().add(creerMesh(entree.getValue(), points, materiau));
        }
        return modele;
    }

    private static int indiceSommet(String jeton, int nombreSommets) {
        int separateur = jeton.indexOf('/');
        String valeur = separateur >= 0 ? jeton.substring(0, separateur) : jeton;
        int indice = Integer.parseInt(valeur);
        return indice > 0 ? indice - 1 : nombreSommets + indice;
    }

    private static MeshView creerMesh(List<int[]> triangles, List<float[]> points, PhongMaterial materiau) {
        Map<Integer, Integer> correspondance = new LinkedHashMap<>();
        List<Float> coordonnees = new ArrayList<>();

        for (int[] triangle : triangles) {
            for (int indice : triangle) {
                if (!correspondance.containsKey(indice)) {
                    correspondance.put(indice, correspondance.size());
                    float[] point = points.get(indice);
                    coordonnees.add(point[0]);
                    coordonnees.add(point[1]);
                    coordonnees.add(point[2]);
                }
            }
        }

        float[] pointsLocaux = new float[coordonnees.size()];
        for (int i = 0; i < coordonnees.size(); i++) {
            pointsLocaux[i] = coordonnees.get(i);
        }

        int[] faces = new int[triangles.size() * 6];
        int curseur = 0;
        for (int[] triangle : triangles) {
            faces[curseur++] = correspondance.get(triangle[0]);
            faces[curseur++] = 0;
            faces[curseur++] = correspondance.get(triangle[1]);
            faces[curseur++] = 0;
            faces[curseur++] = correspondance.get(triangle[2]);
            faces[curseur++] = 0;
        }

        TriangleMesh mesh = new TriangleMesh();
        mesh.getPoints().addAll(pointsLocaux);
        mesh.getTexCoords().addAll(0.0f, 0.0f);
        mesh.getFaces().addAll(faces);

        MeshView vue = new MeshView(mesh);
        vue.setMaterial(materiau);
        return vue;
    }
}
