"""
============================================================================
PROJETO: Copilot Ultra 3D System (Puter.ai + Pollinations Bridge)
DESENVOLVEDOR & AUTOR: Henrique De Carvalho
CONTATO / WHATSAPP: +55 (21) 98315-8911
E-MAIL: rickjax123@gmail.com
PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
============================================================================

Ponte 100% GRATUITA e SEM API KEY para:
  - Geracao de imagens (mascote, avatares, roupas, corpos, cenas)
  - Texto para fala (TTS) com dezenas de vozes
  - Modelos 3D (corpo do mascote)
  - Texto/IA (chat completions)

Provedores usados (nenhum exige cartao de credito):
  1. Pollinations.ai  -> gen.pollinations.ai (imagem, audio, 3d, texto)
  2. Puter.ai         -> puter.com (imagens e TTS ilimitados, client-side)

Este modulo expoe endpoints FastAPI que retornam URLs diretas e dados
para o app Android consumir sem que o servidor precise de chaves pagas.
"""

from fastapi import APIRouter, Header, HTTPException, Query
from pydantic import BaseModel
import os, urllib.parse, time, requests

router = APIRouter(prefix="/ai", tags=["ai-gratuito"])

def _validar_token(x_token: str | None):
    token = os.getenv("COPILOT_TOKEN", "").strip()
    if not token or x_token != token:
        raise HTTPException(status_code=401, detail="Token invalido ou ausente")

class ImagemRequest(BaseModel):
    prompt: str
    model: str | None = None
    width: int = 512
    height: int = 512
    seed: int | None = None
    negative_prompt: str | None = None

class VozRequest(BaseModel):
    texto: str
    voz: str | None = "nova"
    engine: str | None = None

class TextoRequest(BaseModel):
    mensagem: str
    modelo: str | None = None

POLLINATIONS_BASE = "https://gen.pollinations.ai"
POLLINATIONS_TEXT_BASE = "https://text.pollinations.ai"
POLLINATIONS_IMAGE_MODELS = ["black-forest-labs/flux.1-schnell", "flux", "stable-diffusion-xl"]
POLLINATIONS_VOZES = ["alloy","echo","fable","onyx","nova","shimmer","ash","ballad","coral","sage","verse","rachel","bella","charlotte","sarah","emily","lily","matilda","adam","arnold","josh","sam","daniel","charlie","james","george","brian","callum","liam","fin","antoni"]

PUTER_VOZES_ENGINES = {
    "polly": ["Joanna","Matthew","Ivy","Joey","Justin","Kendra","Kimberly","Salli"],
    "gemini": ["Puck","Charon","Kore","Fenrir","Aoede"],
    "xai": ["eve","ara","rex","sal","leo"],
    "speechify": ["geffen_32","dominic_32","harper_32","hugh_32","imogen_32"],
}
