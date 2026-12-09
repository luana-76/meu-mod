"""Pre-visualizacao de cima (opcional) das estruturas geradas. Requer matplotlib."""
import os
import hashlib
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import numpy as np
from cidades_lib import AIR, F, bname

KNOWN = {
    'grass_block': (0.35, 0.55, 0.25), 'coarse_dirt': (0.45, 0.33, 0.22), 'gravel': (0.55, 0.55, 0.55),
    'gray_concrete': (0.25, 0.25, 0.27), 'stone': (0.45, 0.45, 0.45), 'andesite': (0.5, 0.5, 0.5),
    'light_gray_concrete': (0.7, 0.7, 0.7), 'yellow_concrete': (0.9, 0.75, 0.1),
    'chest': (0.9, 0.5, 0.0), 'barrel': (0.8, 0.45, 0.1), 'water': (0.2, 0.4, 0.9),
    'red_concrete': (0.8, 0.1, 0.1), 'white_concrete': (0.95, 0.95, 0.95),
}


def color(name):
    if name in KNOWN:
        return KNOWN[name]
    h = hashlib.md5(name.encode()).digest()
    return (0.3 + h[0] / 400, 0.3 + h[1] / 400, 0.3 + h[2] / 400)


def render(parts, outdir):
    os.makedirs(outdir, exist_ok=True)
    for name, G in parts.items():
        img = np.zeros((G.d, G.w, 3))
        for x in range(G.w):
            for z in range(G.d):
                top = None
                for y in range(G.h - 1, -1, -1):
                    b = G.b.get((x, y, z))
                    if b is not None and b != AIR:
                        top = (y, b)
                        break
                if top:
                    c = np.array(color(bname(top[1])))
                    shade = min(1.0, 0.65 + 0.35 * (top[0] - F) / 14)
                    img[z, x] = c * shade
        fig = plt.figure(figsize=(9, 9 * G.d / G.w))
        plt.imshow(img, interpolation='nearest')
        plt.axis('off')
        plt.tight_layout(pad=0)
        fig.savefig(os.path.join(outdir, name + '.png'), dpi=90)
        plt.close(fig)
