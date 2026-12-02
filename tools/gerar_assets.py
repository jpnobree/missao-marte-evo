#!/usr/bin/env python3
"""Gera os recursos do jogo (imagens, fonte bitmap e efeitos sonoros) em ../assets.

Tudo é desenhado/sintetizado por código, então não há arquivo de terceiros nem licença a respeitar. Para trocar
qualquer recurso por um desenho ou som próprio, basta substituir o arquivo em assets/ mantendo o nome.
Requisitos: Python 3.8+ e Pillow (pip install pillow). Uso:  python3 tools/gerar_assets.py [imagens] [fonte] [audio]  (sem argumentos gera tudo)
"""
import math
import os
import random
import struct
import sys
import wave

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
IMG = os.path.join(RAIZ, "img")
AUDIO = os.path.join(RAIZ, "audio")
FONTES = os.path.join(RAIZ, "fonts")
for pasta in (IMG, AUDIO, FONTES):
    os.makedirs(pasta, exist_ok=True)

T = 256   # tamanho final dos sprites (o jogo gera mipmaps, então reduzir não serrilha)
S = 2     # supersampling para bordas suaves
N = T * S


def vazio(tam=N):
    return Image.new("RGBA", (tam, tam), (0, 0, 0, 0))


def salvar(img, nome, lado=T):
    img.resize((lado, lado), Image.LANCZOS).save(os.path.join(IMG, nome))


def p(*valores):
    return [v * S for v in valores]


def fonte(tamanho, negrito=True):
    candidatos = ["DejaVuSans-Bold.ttf", "LiberationSans-Bold.ttf", "arialbd.ttf"] if negrito else \
        ["DejaVuSans.ttf", "LiberationSans-Regular.ttf", "arial.ttf"]
    for c in candidatos:
        try:
            return ImageFont.truetype(c, tamanho)
        except OSError:
            continue
    raise SystemExit("Nenhuma fonte TrueType encontrada (instale DejaVu ou Liberation).")


# ----------------------------------------------------------------------------- utilidades de pintura

def mascara(desenhar, tam=N):
    """Máscara (L) com o que `desenhar` pintar em 255."""
    m = Image.new("L", (tam, tam), 0)
    desenhar(ImageDraw.Draw(m))
    return m


def anel(caixa_fora, caixa_dentro):
    return mascara(lambda m: (m.ellipse(p(*caixa_fora), fill=255), m.ellipse(p(*caixa_dentro), fill=0)))


def linear(c1, c2, angulo=90, tam=N):
    """Degradê de c1 para c2; angulo 90 = de cima para baixo, 0 = da esquerda para a direita."""
    faixa = Image.new("RGBA", (256, 1))
    for i in range(256):
        faixa.putpixel((i, 0), tuple(int(a + (b - a) * i / 255) for a, b in zip(c1, c2)))
    g = faixa.resize((tam * 2, tam * 2)).rotate(-angulo, resample=Image.BICUBIC)
    o = tam // 2
    return g.crop((o, o, o + tam, o + tam))


def radial(c_dentro, c_fora, cx, cy, r, tam=N):
    """Degradê circular de c_dentro (em cx,cy) até c_fora (a r pixels); coordenadas já na escala da tela."""
    m = Image.new("L", (tam, tam))
    m.putdata([min(255, int(255 * math.hypot(x - cx, y - cy) / r)) for y in range(tam) for x in range(tam)])
    return Image.composite(Image.new("RGBA", (tam, tam), c_fora), Image.new("RGBA", (tam, tam), c_dentro), m)


def pintar(img, forma, tinta):
    """Pinta `tinta` (cor RGBA ou imagem) sobre `img` onde a máscara `forma` permite."""
    src = tinta.copy() if isinstance(tinta, Image.Image) else Image.new("RGBA", img.size, tinta)
    src.putalpha(ImageChops.multiply(src.getchannel("A"), forma))
    img.alpha_composite(src)


def brilho(img, forma, cor, raio):
    pintar(img, forma.filter(ImageFilter.GaussianBlur(raio * S)), cor)


def contorno(img, forma, cor=(10, 14, 26, 255), espessura=7):
    pintar(img, forma.filter(ImageFilter.MaxFilter(espessura)), cor)


# ----------------------------------------------------------------------------- sprites

def nave():
    """Nave de resgate vista de cima, apontando para cima (o jogo gira o sprite na direção do movimento)."""
    img = vazio()
    corpo = mascara(lambda m: m.polygon(p(128, 12, 150, 62, 158, 166, 148, 212, 108, 212, 98, 166, 106, 62), fill=255))
    asas = mascara(lambda m: (m.polygon(p(110, 92, 26, 182, 24, 214, 104, 198), fill=255),
                              m.polygon(p(146, 92, 230, 182, 232, 214, 152, 198), fill=255)))
    canards = mascara(lambda m: (m.polygon(p(108, 70, 76, 104, 78, 116, 106, 104), fill=255),
                                 m.polygon(p(148, 70, 180, 104, 178, 116, 150, 104), fill=255)))
    silhueta = ImageChops.lighter(ImageChops.lighter(corpo, asas), canards)

    brilho(img, mascara(lambda m: m.ellipse(p(100, 196, 156, 254), fill=255)), (255, 130, 40, 255), 9)
    brilho(img, mascara(lambda m: m.ellipse(p(112, 204, 144, 238), fill=255)), (255, 235, 170, 255), 4)
    contorno(img, silhueta)

    pintar(img, ImageChops.lighter(asas, canards), linear((185, 195, 215, 255), (70, 80, 102, 255), 90))
    faixa = mascara(lambda m: m.rectangle(p(0, 176, 256, 190), fill=255))
    pintar(img, ImageChops.multiply(asas, faixa), (240, 96, 40, 255))
    pintar(img, corpo, linear((105, 115, 138, 255), (240, 244, 250, 255), 0))
    pintar(img, mascara(lambda m: m.polygon(p(122, 30, 128, 22, 134, 200, 124, 200), fill=255)), (255, 255, 255, 90))

    d = ImageDraw.Draw(img)
    for y in (140, 176):
        d.line(p(104, y, 152, y), fill=(40, 48, 70, 150), width=2 * S)
    d.ellipse(p(108, 202, 126, 222), fill=(36, 40, 56, 255))
    d.ellipse(p(130, 202, 148, 222), fill=(36, 40, 56, 255))

    cabine = mascara(lambda m: m.ellipse(p(113, 54, 143, 118), fill=255))
    contorno(img, cabine, (15, 30, 55, 255), 5)
    pintar(img, cabine, radial((160, 235, 255, 255), (10, 50, 110, 255), 122 * S, 70 * S, 50 * S))
    pintar(img, mascara(lambda m: m.ellipse(p(119, 62, 127, 82), fill=255)), (255, 255, 255, 190))

    for x, cor in ((30, (255, 70, 70, 255)), (226, (80, 255, 140, 255))):
        luz = mascara(lambda m: m.ellipse(p(x - 6, 200, x + 6, 212), fill=255))
        brilho(img, luz, cor, 5)
        pintar(img, luz, (255, 255, 255, 255))
    salvar(img, "nave.png")


def inimigo():
    """Disco alienígena visto de cima."""
    img = vazio()
    disco = mascara(lambda m: m.ellipse(p(20, 20, 236, 236), fill=255))
    brilho(img, disco, (255, 40, 90, 190), 12)
    contorno(img, disco, (30, 6, 20, 255))
    pintar(img, disco, radial((215, 70, 100, 255), (70, 10, 38, 255), 100 * S, 92 * S, 160 * S))
    pintar(img, anel((50, 50, 206, 206), (62, 62, 194, 194)), (40, 6, 24, 255))
    for i in range(10):
        a = 2 * math.pi * i / 10
        x, y = 128 + 98 * math.cos(a), 128 + 98 * math.sin(a)
        luz = mascara(lambda m: m.ellipse(p(x - 8, y - 8, x + 8, y + 8), fill=255))
        brilho(img, luz, (255, 210, 80, 255), 5)
        pintar(img, luz, (255, 248, 200, 255))
    cupula = mascara(lambda m: m.ellipse(p(80, 80, 176, 176), fill=255))
    brilho(img, cupula, (110, 255, 170, 255), 7)
    pintar(img, cupula, radial((205, 255, 225, 255), (15, 110, 70, 255), 110 * S, 104 * S, 72 * S))
    d = ImageDraw.Draw(img)
    d.ellipse(p(104, 114, 122, 136), fill=(8, 30, 18, 255))
    d.ellipse(p(134, 114, 152, 136), fill=(8, 30, 18, 255))
    pintar(img, anel((92, 90, 150, 140), (98, 100, 160, 150)), (255, 255, 255, 150))
    salvar(img, "inimigo.png")


def asteroide():
    rnd = random.Random(7)
    img = vazio()
    pts = []
    for i in range(18):
        ang = 2 * math.pi * i / 18
        r = 96 + rnd.uniform(-16, 10)
        pts.append(((128 + r * math.cos(ang)) * S, (128 + r * math.sin(ang)) * S))
    rocha = mascara(lambda m: m.polygon(pts, fill=255))
    contorno(img, rocha, (22, 18, 18, 255))
    pintar(img, rocha, radial((182, 166, 154, 255), (52, 45, 42, 255), 92 * S, 84 * S, 190 * S))
    d = ImageDraw.Draw(img)
    for cx, cy, r in ((96, 104, 20), (160, 150, 26), (136, 70, 12), (98, 170, 14), (180, 98, 10)):
        d.ellipse(p(cx - r + 3, cy - r + 3, cx + r + 3, cy + r + 3), fill=(176, 160, 148, 255))
        d.ellipse(p(cx - r, cy - r, cx + r, cy + r), fill=(70, 62, 58, 255))
        d.ellipse(p(cx - r + 4, cy - r + 4, cx + r - 2, cy + r - 2), fill=(92, 82, 76, 255))
    pintar(img, rocha, radial((0, 0, 0, 0), (0, 0, 0, 120), 100 * S, 92 * S, 150 * S))
    salvar(img, "asteroide.png")


def capsula(nome, cor, tripulante):
    """Cápsula de resgate flutuando no setor, com o tripulante visível pela janela. A cor do anel indica o tipo."""
    img = vazio()
    casco = mascara(lambda m: m.ellipse(p(26, 26, 230, 230), fill=255))
    brilho(img, casco, cor[:3] + (210,), 11)
    contorno(img, casco)
    pintar(img, casco, radial((230, 235, 244, 255), (92, 102, 124, 255), 96 * S, 86 * S, 180 * S))
    pintar(img, anel((38, 38, 218, 218), (56, 56, 200, 200)), cor)
    for i in range(4):
        a = math.pi / 4 + i * math.pi / 2
        x, y = 128 + 82 * math.cos(a), 128 + 82 * math.sin(a)
        luz = mascara(lambda m: m.ellipse(p(x - 5, y - 5, x + 5, y + 5), fill=255))
        brilho(img, luz, (255, 255, 255, 255), 3)
        pintar(img, luz, (255, 255, 255, 255))
    vidro = mascara(lambda m: m.ellipse(p(62, 62, 194, 194), fill=255))
    contorno(img, vidro, (20, 26, 44, 255), 5)
    pintar(img, vidro, radial((52, 86, 140, 255), (8, 14, 32, 255), 128 * S, 108 * S, 96 * S))
    pessoa = vazio()
    tripulante(ImageDraw.Draw(pessoa))
    pintar(img, vidro, pessoa)
    pintar(img, anel((72, 70, 150, 126), (80, 84, 164, 148)), (255, 255, 255, 120))
    salvar(img, nome)


def rosto(d, roupa):
    d.ellipse(p(74, 150, 182, 236), fill=roupa)
    d.ellipse(p(98, 84, 158, 146), fill=(255, 214, 172, 255), outline=(120, 76, 50, 255), width=2 * S)
    d.ellipse(p(112, 108, 120, 118), fill=(28, 34, 52, 255))
    d.ellipse(p(136, 108, 144, 118), fill=(28, 34, 52, 255))
    d.arc(p(114, 112, 142, 134), 20, 160, fill=(130, 56, 30, 255), width=2 * S)


def professor():
    def desenhar(d):
        rosto(d, (34, 160, 92, 255))
        d.polygon(p(82, 92, 128, 70, 174, 92, 128, 110), fill=(24, 28, 44, 255))
        d.rectangle(p(108, 92, 148, 104), fill=(24, 28, 44, 255))
        d.line(p(166, 94, 166, 126), fill=(250, 204, 21, 255), width=3 * S)
    capsula("professor.png", (52, 211, 120, 255), desenhar)


def engenheiro():
    def desenhar(d):
        rosto(d, (234, 106, 26, 255))
        d.pieslice(p(96, 68, 160, 124), 180, 360, fill=(250, 200, 30, 255), outline=(150, 96, 10, 255), width=2 * S)
        d.rectangle(p(90, 94, 166, 102), fill=(250, 200, 30, 255), outline=(150, 96, 10, 255), width=2 * S)
    capsula("engenheiro.png", (251, 146, 60, 255), desenhar)


def astronauta():
    def desenhar(d):
        d.ellipse(p(74, 150, 182, 236), fill=(232, 236, 246, 255))
        d.rectangle(p(116, 168, 140, 186), fill=(56, 189, 248, 255))
        d.ellipse(p(88, 70, 168, 150), fill=(236, 240, 248, 255), outline=(110, 120, 140, 255), width=2 * S)
        d.rounded_rectangle(p(100, 90, 156, 134), radius=16 * S, fill=(18, 84, 140, 255))
        d.ellipse(p(108, 96, 122, 110), fill=(190, 232, 255, 255))
    capsula("astronauta.png", (56, 189, 248, 255), desenhar)


def plataforma():
    """Estação de pouso: octógono com faixa de perigo, círculo de pouso e o L."""
    img = vazio()
    pts = [((128 + 118 * math.cos(math.radians(22.5 + 45 * k))) * S, (128 + 118 * math.sin(math.radians(22.5 + 45 * k))) * S)
           for k in range(8)]
    base = mascara(lambda m: m.polygon(pts, fill=255))
    brilho(img, base, (255, 196, 60, 150), 9)
    contorno(img, base)
    pintar(img, base, radial((100, 110, 132, 255), (34, 40, 54, 255), 104 * S, 96 * S, 170 * S))
    listras = vazio()
    dl = ImageDraw.Draw(listras)
    for k in range(28):
        dl.pieslice(p(20, 20, 236, 236), k * 360 / 28, (k + 1) * 360 / 28,
                    fill=(250, 196, 30, 255) if k % 2 == 0 else (26, 28, 36, 255))
    pintar(img, anel((30, 30, 226, 226), (48, 48, 208, 208)), listras)
    pintar(img, mascara(lambda m: m.ellipse(p(52, 52, 204, 204), fill=255)),
           radial((40, 62, 96, 255), (14, 22, 40, 255), 128 * S, 116 * S, 90 * S))
    ImageDraw.Draw(img).ellipse(p(66, 66, 190, 190), outline=(90, 220, 255, 255), width=3 * S)
    letra = mascara(lambda m: m.text((128 * S, 130 * S), "L", font=fonte(108 * S), fill=255, anchor="mm"))
    brilho(img, letra, (255, 200, 40, 255), 6)
    pintar(img, letra, (255, 214, 60, 255))
    for k in range(8):
        a = math.radians(45 * k)
        x, y = 128 + 108 * math.cos(a), 128 + 108 * math.sin(a)
        luz = mascara(lambda m: m.ellipse(p(x - 5, y - 5, x + 5, y + 5), fill=255))
        brilho(img, luz, (90, 255, 150, 255), 4)
        pintar(img, luz, (220, 255, 230, 255))
    salvar(img, "plataforma.png")


def coracao():
    """Vida do HUD: coração vermelho com brilho e reflexo."""
    img = vazio()
    pts = []
    for i in range(120):
        a = 2 * math.pi * i / 120
        x = 16 * math.sin(a) ** 3
        y = 13 * math.cos(a) - 5 * math.cos(2 * a) - 2 * math.cos(3 * a) - math.cos(4 * a)
        pts.append(((128 + x * 6.4) * S, (118 - y * 6.4) * S))
    forma = mascara(lambda m: m.polygon(pts, fill=255))
    brilho(img, forma, (255, 60, 90, 200), 9)
    contorno(img, forma, (60, 6, 18, 255))
    pintar(img, forma, radial((255, 120, 140, 255), (190, 18, 50, 255), 96 * S, 80 * S, 170 * S))
    pintar(img, mascara(lambda m: m.ellipse(p(70, 62, 108, 92), fill=255)), (255, 255, 255, 150))
    salvar(img, "coracao.png")


def setor():
    """Célula do setor: vidro holográfico translúcido com marcas nos cantos (as estrelas aparecem por trás)."""
    img = Image.new("RGBA", (N, N), (8, 20, 42, 150))
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, N - 1, N - 1), outline=(70, 170, 230, 80), width=2 * S)
    m, c = 8 * S, 18 * S
    for x, y, sx, sy in ((m, m, 1, 1), (N - m, m, -1, 1), (m, N - m, 1, -1), (N - m, N - m, -1, -1)):
        d.line((x, y, x + sx * c, y), fill=(110, 220, 255, 130), width=2 * S)
        d.line((x, y, x, y + sy * c), fill=(110, 220, 255, 130), width=2 * S)
    h = N // 2
    d.line((h - 8 * S, h, h + 8 * S, h), fill=(110, 210, 255, 60), width=2 * S)
    d.line((h, h - 8 * S, h, h + 8 * S), fill=(110, 210, 255, 60), width=2 * S)
    salvar(img, "setor.png")


def brilho_textura():
    """Mancha de luz branca com borda suave; o jogo tinge e soma para fazer brilhos e chamas."""
    tam = 128
    c = (tam - 1) / 2
    alfa = Image.new("L", (tam, tam))
    alfa.putdata([int(255 * max(0.0, 1 - math.hypot(x - c, y - c) / c) ** 2) for y in range(tam) for x in range(tam)])
    img = Image.new("RGBA", (tam, tam), (255, 255, 255, 0))
    img.putalpha(alfa)
    img.save(os.path.join(IMG, "brilho.png"))


def planeta():
    """Marte para o menu: esfera iluminada pela esquerda, calota polar e atmosfera."""
    tam, c, r = 512, 256, 214
    img = vazio(tam)
    disco = mascara(lambda m: m.ellipse((c - r, c - r, c + r, c + r), fill=255), tam)
    pintar(img, disco.filter(ImageFilter.GaussianBlur(18)), (255, 120, 60, 150))
    pintar(img, disco, radial((246, 150, 92, 255), (150, 52, 26, 255), c - 70, c - 80, r * 1.5, tam))
    rnd = random.Random(4)
    manchas = vazio(tam)
    dm = ImageDraw.Draw(manchas)
    for _ in range(120):
        x, y = rnd.randint(c - r, c + r), rnd.randint(c - r, c + r)
        w, h = rnd.randint(6, 40), rnd.randint(4, 20)
        cor = (120, 40, 22, 100) if rnd.random() < 0.8 else (255, 186, 130, 45)
        dm.ellipse((x - w, y - h, x + w, y + h), fill=cor)
    pintar(img, disco, manchas.filter(ImageFilter.GaussianBlur(3)))
    calota = mascara(lambda m: m.ellipse((c - 86, c - r - 14, c + 86, c - r + 42), fill=255), tam)
    pintar(img, ImageChops.multiply(calota.filter(ImageFilter.GaussianBlur(5)), disco), (250, 244, 240, 230))
    pintar(img, disco, radial((0, 0, 0, 0), (6, 4, 18, 235), c - 96, c - 104, r * 1.35, tam))
    borda = mascara(lambda m: m.ellipse((c - r, c - r, c + r, c + r), outline=255, width=5), tam)
    pintar(img, borda.filter(ImageFilter.GaussianBlur(3)), (255, 190, 140, 170))
    img.save(os.path.join(IMG, "planeta.png"))


def fundo():
    w, h = 1280, 720
    img = Image.new("RGBA", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / h
        d.line([(0, y), (w, y)], fill=(int(5 + 12 * t), int(7 + 6 * t), int(20 + 22 * t), 255))
    nebulosa = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    dn = ImageDraw.Draw(nebulosa)
    for cx, cy, rx, ry, cor in ((260, 210, 330, 180, (120, 40, 170, 80)), (1010, 520, 360, 200, (30, 90, 190, 80)),
                                (690, 690, 420, 140, (200, 70, 60, 55)), (1080, 110, 260, 150, (30, 150, 170, 50)),
                                (520, 420, 220, 120, (90, 50, 160, 40))):
        dn.ellipse((cx - rx, cy - ry, cx + rx, cy + ry), fill=cor)
    img.alpha_composite(nebulosa.filter(ImageFilter.GaussianBlur(90)))
    rnd = random.Random(11)
    d = ImageDraw.Draw(img)
    for i in range(320):
        x, y = rnd.randrange(w), rnd.randrange(h)
        c = rnd.randint(110, 255)
        r = 1.6 if i % 9 == 0 else 0.8
        d.ellipse((x - r, y - r, x + r, y + r), fill=(c, c, min(255, c + 25), 255))
        if i % 23 == 0:
            d.line((x - 5, y, x + 5, y), fill=(c, c, 255, 120))
            d.line((x, y - 5, x, y + 5), fill=(c, c, 255, 120))
    img.convert("RGB").save(os.path.join(IMG, "fundo.png"))


# ----------------------------------------------------------------------------- fonte bitmap (formato BMFont .fnt)

FONTES_TTF = os.path.join(os.path.dirname(os.path.abspath(__file__)), "fontes")  # Orbitron e Exo 2 (licença OFL)


def ttf(arquivo, tamanho, peso):
    f = ImageFont.truetype(os.path.join(FONTES_TTF, arquivo), tamanho)
    f.set_variation_by_axes([peso])
    return f


COM_TIL = {chr(0xC3): "A", chr(0xD5): "O", chr(0xE3): "a", chr(0xF5): "o"}  # Ã Õ ã õ


def fonte_bitmap(nome, f, reserva=None, til=None):
    """Gera assets/fonts/<nome>.fnt + .png (formato BMFont). Caracteres que `f` não tem saem da fonte `reserva`.
    Com `til`, as letras com til usam a letra de `f` e o til (arredondado) da fonte `til`."""
    ascent, descent = f.getmetrics()
    sem_glifo = (f.getbbox(chr(0x4E00)), f.getlength(chr(0x4E00)))
    caracteres = list(range(32, 127)) + list(range(160, 256)) + [ord(c) for c in "–—“”‘’•…"]
    largura_atlas = altura_atlas = 1024
    atlas = Image.new("RGBA", (largura_atlas, altura_atlas), (0, 0, 0, 0))
    d = ImageDraw.Draw(atlas)
    x = y = 3
    linha_h = 0
    linhas = []
    for cod in caracteres:
        ch = chr(cod)
        fc = reserva if reserva and (f.getbbox(ch), f.getlength(ch)) == sem_glifo else f
        avanco = int(round(fc.getlength(ch)))
        l, t, r, b = fc.getbbox(ch, anchor="ls")
        t += ascent
        b += ascent
        w, h = max(0, r - l), max(0, b - t)
        if x + w + 3 > largura_atlas:
            x, y, linha_h = 3, y + linha_h + 3, 0
        if y + h + 3 > altura_atlas:
            raise SystemExit("Atlas da fonte pequeno demais")
        if til and ch in COM_TIL:
            base = COM_TIL[ch]
            caixa = Image.new("L", (fc.size * 2, fc.size * 2), 0)
            ImageDraw.Draw(caixa).text((0, fc.size * 1.5), base, font=fc, fill=255, anchor="ls")
            bx0, by0, bx1, _ = caixa.getbbox()
            by0 -= int(fc.size * 1.5)  # topo da letra em relação à linha de base
            # caixa justa do til: desenha numa imagem à parte (getbbox do Pillow não é justo na vertical)
            tmp = Image.new("L", (til.size * 2, til.size * 2), 0)
            ImageDraw.Draw(tmp).text((0, til.size * 1.5), "~", font=til, fill=255, anchor="ls")
            tx0, ty0, tx1, ty1 = tmp.getbbox()
            sinal = tmp.crop((tx0, ty0, tx1, ty1))
            ox, oy = x - l, y - t + ascent
            d.text((ox, oy), base, font=fc, fill=(255, 255, 255, 255), anchor="ls")
            px = int(ox + (bx0 + bx1) / 2 - (tx1 - tx0) / 2)
            py = int(oy + by0 - f.size * 0.06 - (ty1 - ty0))
            atlas.paste((255, 255, 255, 255), (px, py), sinal)
        elif w and h:
            d.text((x - l, y - t + ascent), ch, font=fc, fill=(255, 255, 255, 255), anchor="ls")
        linhas.append(f'char id={cod} x={x} y={y} width={w} height={h} xoffset={l} yoffset={t} xadvance={avanco} page=0 chnl=15')
        x += w + 3
        linha_h = max(linha_h, h)
    atlas.save(os.path.join(FONTES, nome + ".png"))
    cabecalho = [
        f'info face="{nome}" size={f.size} bold=1 italic=0 charset="" unicode=1 stretchH=100 smooth=1 aa=1 padding=0,0,0,0 spacing=0,0',
        f'common lineHeight={ascent + descent} base={ascent} scaleW={largura_atlas} scaleH={altura_atlas} pages=1 packed=0',
        f'page id=0 file="{nome}.png"',
        f'chars count={len(linhas)}',
    ]
    with open(os.path.join(FONTES, nome + ".fnt"), "w", encoding="utf-8") as arq:
        arq.write(chr(10).join(cabecalho + linhas) + chr(10))


def fontes_bitmap():
    texto = ttf("Exo2.ttf", 40, 600)
    fonte_bitmap("fonte", texto)
    fonte_bitmap("titulo", ttf("Orbitron.ttf", 56, 800), reserva=ttf("Exo2.ttf", 56, 800), til=ttf("Exo2.ttf", 62, 800))


# ----------------------------------------------------------------------------- efeitos sonoros (WAV 16 bits mono)

TAXA = 22050


def tom(freq, dur, vol=0.5, forma="seno", decai=True):
    n = int(TAXA * dur)
    saida = []
    for i in range(n):
        t = i / TAXA
        fase = 2 * math.pi * freq * t
        v = math.sin(fase) if forma == "seno" else (1.0 if math.sin(fase) >= 0 else -1.0)
        env = (1 - i / n) ** 1.5 if decai else min(1.0, i / (0.01 * TAXA), (n - i) / (0.01 * TAXA))
        saida.append(v * vol * env)
    return saida


def ruido(dur, vol=0.6):
    rnd = random.Random(5)
    n = int(TAXA * dur)
    return [(rnd.uniform(-1, 1)) * vol * (1 - i / n) ** 2 for i in range(n)]


def somar(*trilhas):
    n = max(len(t) for t in trilhas)
    return [sum(t[i] for t in trilhas if i < len(t)) for i in range(n)]


def sequencia(notas):
    saida = []
    for freq, dur, vol, forma in notas:
        saida += tom(freq, dur, vol, forma)
    return saida


def gravar(nome, amostras):
    with wave.open(os.path.join(AUDIO, nome), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(TAXA)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, a)) * 32000)) for a in amostras))


def audios():
    gravar("passo.wav", tom(330, 0.05, 0.25, "quadrada"))
    gravar("clique.wav", tom(660, 0.04, 0.3))
    gravar("resgate.wav", sequencia([(660, 0.09, 0.4, "seno"), (880, 0.16, 0.4, "seno")]))
    gravar("todos.wav", sequencia([(523, 0.1, 0.4, "seno"), (659, 0.1, 0.4, "seno"), (784, 0.1, 0.4, "seno"), (1047, 0.22, 0.4, "seno")]))
    gravar("colisao.wav", somar(ruido(0.35, 0.7), tom(90, 0.35, 0.6)))
    gravar("vitoria.wav", sequencia([(523, 0.12, 0.4, "quadrada"), (659, 0.12, 0.4, "quadrada"), (784, 0.12, 0.4, "quadrada"),
                                     (1047, 0.12, 0.4, "quadrada"), (784, 0.1, 0.4, "quadrada"), (1047, 0.35, 0.4, "quadrada")]))
    gravar("derrota.wav", sequencia([(392, 0.2, 0.45, "quadrada"), (330, 0.2, 0.45, "quadrada"), (262, 0.2, 0.45, "quadrada"),
                                     (196, 0.45, 0.45, "quadrada")]))


TAREFAS = {
    "imagens": (nave, coracao, inimigo, asteroide, professor, engenheiro, astronauta, plataforma, setor, brilho_textura, planeta, fundo),
    "fonte": (fontes_bitmap,),
    "audio": (audios,),
}

if __name__ == "__main__":
    for grupo in sys.argv[1:] or list(TAREFAS):
        for gerar in TAREFAS[grupo]:
            gerar()
    print("Recursos gerados em", os.path.abspath(RAIZ))
