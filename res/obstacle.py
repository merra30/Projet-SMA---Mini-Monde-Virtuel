from PIL import Image
import numpy as np

# --- Paramètres ---
IMG_PATH = "res/map_obstacles.png"   # ton fichier
GRID_W = 60      # largeur de la grille SMA
GRID_H = 40      # hauteur de la grille SMA

# ------------------------------------------------------------
# Charger l'image
img = Image.open(IMG_PATH).convert("RGB")
W, H = img.size
pixels = img.load()

print("Image chargée :", W, "x", H)

# Taille d’une cellule
cell_w = W / GRID_W
cell_h = H / GRID_H

grid = np.zeros((GRID_H, GRID_W), dtype=int)

for gy in range(GRID_H):
    for gx in range(GRID_W):

        # Une cellule = zone rectangle -> on prend le pixel central
        px = int((gx + 0.5) * cell_w)
        py = int((gy + 0.5) * cell_h)

        r, g, b = pixels[px, py]

        if r == 255 and g == 0 and b == 0:
            grid[gy, gx] = 1  # obstacle

print("\n--- Grille 60x40 (0 = libre, 1 = obstacle) ---\n")

for row in grid:
    print("".join(str(v) for v in row))

# Si tu veux l’enregistrer dans un fichier texte :
with open("grid_60x40.txt", "w") as f:
    for row in grid:
        f.write("".join(str(v) for v in row) + "\n")

print("\nGrille sauvegardée dans grid_60x40.txt")
