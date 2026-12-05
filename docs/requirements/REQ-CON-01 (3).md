# ID Ufficiale: REQ-NF-USA-07
Il sistema **deve** bloccare la pubblicazione di file che non corrispondono ai tipi supportati (JPG/PNG).
Un file è considerato JPG se il tipo MIME dichiarato è `image/jpeg` e i primi byte sono `FF D8 FF`;
è considerato PNG se il tipo MIME dichiarato è `image/png` e i primi byte sono `89 50 4E 47 0D 0A 1A 0A`.
Ogni altro caso (MIME non ammesso, firma non corrispondente, MIME e firma incoerenti) è un formato non supportato.
