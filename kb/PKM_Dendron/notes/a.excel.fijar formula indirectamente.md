---
id: kyzk59wf2b1ikp4yaiwngoh
title: Fijar Formula Indirectamente en celda
desc: ''
updated: 1730988005786
created: 1730987872339
---

## Escenario a resolver en excel:

A1: Cantidad
A2: 10
A3: 20
A4: 30
A5: 40

A7: formula de suma y que baje a medida que se agreguen más filas a partir de A7

### Solución

Poner en la celda A7  la fórmula

=SUMA(A2:INDIRECTO("A"&FILA()-1))

