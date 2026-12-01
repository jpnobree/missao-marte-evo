#!/usr/bin/env python3
"""Gera os recursos do jogo (imagens, fonte bitmap e efeitos sonoros) em ../assets.

Tudo é desenhado/sintetizado por código, então não há arquivo de terceiros nem licença a respeitar. Para trocar
qualquer recurso por um desenho ou som próprio, basta substituir o arquivo em assets/ mantendo o nome.
Requisitos: Python 3.8+ e Pillow (pip install pillow). Uso:  python3 tools/gerar_assets.py
"""
import math
import os
import random
import struct
import wave

from PIL import Image, ImageDraw, ImageFilter, ImageFont

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
IMG = os.path.join(RAIZ, "img")
AUDIO = os.path.join(RAIZ, "audio")
FONTES = os.path.join(RAIZ, "fonts")
for pasta in (IMG, AUDIO, FONTES):
    os.makedirs(pasta, exist_ok=True)

T = 128   # tamanho final dos sprites
S = 4     # supersampling para bordas suaves


def tela():
    img = Image.new("RGBA", (T * S, T * S), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def salvar(img, nome):
    img.resize((T, T), Image.LANCZOS).save(os.path.join(IMG, nome))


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


# ----------------------------------------------------------------------------- sprites

def nave():
    img, d = tela()
    d.polygon([p(64, 6), p(88, 40), p(88, 92), p(40, 92), p(40, 40)], fill=(226, 232, 240, 255), outline=(71, 85, 105, 255))
    d.polygon([p(40, 70), p(18, 104), p(40, 96)], fill=(220, 38, 38, 255))
    d.polygon([p(88, 70), p(110, 104), p(88, 96)], fill=(220, 38, 38, 255))
    d.ellipse(p(52, 36, 76, 62), fill=(56, 189, 248, 255), outline=(14, 116, 144, 255))
    d.ellipse(p(57, 40, 65, 48), fill=(224, 242, 254, 255))
    d.polygon([p(50, 92), p(78, 92), p(64, 122)], fill=(251, 146, 60, 255))
    d.polygon([p(56, 92), p(72, 92), p(64, 112)], fill=(253, 224, 71, 255))
    salvar(img, "nave.png")


def asteroide():
    rnd = random.Random(7)
    img, d = tela()
    pts = []
    for i in range(14):
        ang = 2 * math.pi * i / 14
        r = 46 + rnd.uniform(-9, 7)
        pts.append((64 + r * math.cos(ang), 64 + r * math.sin(ang)))
    d.polygon([(x * S, y * S) for x, y in pts], fill=(120, 113, 108, 255), outline=(68, 64, 60, 255))
    for cx, cy, r in ((48, 52, 9), (78, 72, 12), (66, 40, 6), (50, 82, 7)):
        d.ellipse(p(cx - r, cy - r, cx + r, cy + r), fill=(87, 83, 78, 255), outline=(60, 56, 52, 255))
    salvar(img, "asteroide.png")


def inimigo():
    img, d = tela()
    d.ellipse(p(36, 22, 92, 72), fill=(147, 197, 253, 220), outline=(30, 64, 175, 255))
    d.ellipse(p(10, 58, 118, 100), fill=(185, 28, 28, 255), outline=(127, 29, 29, 255))
    for cx in (30, 52, 76, 98):
        d.ellipse(p(cx - 6, 74, cx + 6, 86), fill=(254, 240, 138, 255))
    d.ellipse(p(52, 38, 60, 46), fill=(30, 41, 59, 255))
    d.ellipse(p(68, 38, 76, 46), fill=(30, 41, 59, 255))
    salvar(img, "inimigo.png")


def pessoa(nome, roupa, detalhe):
    img, d = tela()
    d.rounded_rectangle(p(34, 62, 94, 118), radius=14 * S, fill=roupa, outline=(30, 41, 59, 255), width=3)
    d.ellipse(p(40, 12, 88, 66), fill=(254, 215, 170, 255), outline=(120, 80, 50, 255), width=3)
    d.ellipse(p(54, 34, 62, 42), fill=(30, 41, 59, 255))
    d.ellipse(p(66, 34, 74, 42), fill=(30, 41, 59, 255))
    d.arc(p(52, 40, 76, 58), 20, 160, fill=(120, 53, 15, 255), width=3)
    detalhe(d)
    salvar(img, nome)


def professor():
    def chapeu(d):
        d.polygon([p(24, 22), p(64, 6), p(104, 22), p(64, 38)], fill=(30, 41, 59, 255))
        d.rectangle(p(50, 24, 78, 36), fill=(30, 41, 59, 255))
        d.line(p(96, 24, 96, 46), fill=(250, 204, 21, 255), width=3 * S)
    pessoa("professor.png", (34, 139, 94, 255), chapeu)


def engenheiro():
    def capacete(d):
        d.pieslice(p(36, 2, 92, 52), 180, 360, fill=(250, 204, 21, 255), outline=(161, 98, 7, 255))
        d.rectangle(p(30, 26, 98, 34), fill=(250, 204, 21, 255), outline=(161, 98, 7, 255))
    pessoa("engenheiro.png", (234, 88, 12, 255), capacete)


def astronauta():
    img, d = tela()
    d.rounded_rectangle(p(34, 62, 94, 118), radius=14 * S, fill=(241, 245, 249, 255), outline=(71, 85, 105, 255), width=3)
    d.rectangle(p(52, 76, 76, 92), fill=(56, 189, 248, 255))
    d.ellipse(p(30, 6, 98, 70), fill=(226, 232, 240, 255), outline=(71, 85, 105, 255), width=3)
    d.rounded_rectangle(p(42, 20, 86, 56), radius=14 * S, fill=(14, 116, 144, 255))
    d.ellipse(p(48, 24, 60, 34), fill=(186, 230, 253, 255))
    salvar(img, "astronauta.png")


def plataforma():
    img, d = tela()
    d.ellipse(p(8, 8, 120, 120), fill=(51, 65, 85, 255), outline=(250, 204, 21, 255), width=5 * S)
    d.ellipse(p(22, 22, 106, 106), outline=(250, 204, 21, 255), width=2 * S)
    f = ImageFont.truetype(fonte(1).path, 70 * S)
    d.text((64 * S, 66 * S), "L", font=f, fill=(250, 204, 21, 255), anchor="mm")
    salvar(img, "plataforma.png")


def solo():
    rnd = random.Random(3)
    img = Image.new("RGBA", (T, T), (150, 70, 45, 255))
    px = img.load()
    for y in range(T):
        for x in range(T):
            v = rnd.randint(-10, 10)
            r, g, b, a = px[x, y]
            px[x, y] = (max(0, r + v), max(0, g + v // 2), max(0, b + v // 3), 255)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, T - 1, T - 1), outline=(96, 44, 28, 255), width=2)
    img.save(os.path.join(IMG, "solo.png"))


def fundo():
    w, h = 1280, 720
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / h
        d.line([(0, y), (w, y)], fill=(int(10 + 14 * t), int(12 + 10 * t), int(34 + 30 * t)))
    rnd = random.Random(11)
    for _ in range(260):
        x, y = rnd.randrange(w), rnd.randrange(h)
        c = rnd.randint(120, 255)
        r = rnd.choice((1, 1, 1, 2))
        d.ellipse((x - r, y - r, x + r, y + r), fill=(c, c, min(255, c + 20)))
    img.save(os.path.join(IMG, "fundo.png"))


# ----------------------------------------------------------------------------- fonte bitmap (formato BMFont .fnt)

def fonte_bitmap():
    tamanho = 32
    f = fonte(tamanho)
    ascent, descent = f.getmetrics()
    altura_linha = ascent + descent
    caracteres = list(range(32, 127)) + list(range(160, 256)) + [ord(c) for c in "–—“”‘’•…"]
    largura_atlas = altura_atlas = 512
    atlas = Image.new("RGBA", (largura_atlas, altura_atlas), (0, 0, 0, 0))
    d = ImageDraw.Draw(atlas)
    x = y = 2
    linha_h = 0
    linhas = []
    for cod in caracteres:
        ch = chr(cod)
        avanco = int(round(f.getlength(ch)))
        l, t, r, b = f.getbbox(ch, anchor="la")
        w, h = max(0, r - l), max(0, b - t)
        if x + w + 2 > largura_atlas:
            x, y, linha_h = 2, y + linha_h + 2, 0
        if y + h + 2 > altura_atlas:
            raise SystemExit("Atlas da fonte pequeno demais")
        if w and h:
            d.text((x - l, y - t), ch, font=f, fill=(255, 255, 255, 255), anchor="la")
        linhas.append(f'char id={cod} x={x} y={y} width={w} height={h} xoffset={l} yoffset={t} xadvance={avanco} page=0 chnl=15')
        x += w + 2
        linha_h = max(linha_h, h)
    atlas.save(os.path.join(FONTES, "fonte.png"))
    cabecalho = [
        f'info face="DejaVu Sans Bold" size={tamanho} bold=1 italic=0 charset="" unicode=1 stretchH=100 smooth=1 aa=1 padding=0,0,0,0 spacing=0,0',
        f'common lineHeight={altura_linha} base={ascent} scaleW={largura_atlas} scaleH={altura_atlas} pages=1 packed=0',
        'page id=0 file="fonte.png"',
        f'chars count={len(linhas)}',
    ]
    with open(os.path.join(FONTES, "fonte.fnt"), "w", encoding="utf-8") as arq:
        arq.write("\n".join(cabecalho + linhas) + "\n")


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


if __name__ == "__main__":
    for gerar in (nave, asteroide, inimigo, professor, engenheiro, astronauta, plataforma, solo, fundo, fonte_bitmap, audios):
        gerar()
    print("Recursos gerados em", os.path.abspath(RAIZ))
