# Programski prevodioci (Compiler Design)

Cilj repozitorijuma je praktično upoznavanje sa osnovnim fazama prevođenja programskih jezika, uključujući leksičku i sintaksnu analizu, kao i generisanje sintaksnih analizatora.

## Korišćene tehnologije

- Java
- JFlex
- Java CUP
- JDK

## Lab1

Zadatak je kreirati **JFlex specifikaciju** za generisanje leksičkog analizatora programskog jezika, prepoznavanjem identifikatora, konstanti, ključnih reči, operatora i komentara na osnovu zadate gramatike.

<img width="348" height="312" alt="image" src="https://github.com/user-attachments/assets/62fd6cde-ef6c-423f-a0dd-db3de56bf9fc" />

```mermaid
flowchart LR
    A["Izvorni kod"] --> B["JFlex leksički analizator"]
    B --> C["Niz tokena"]
```

## Lab2

Zadatak je projektovati i implementirati **LR sintaksni analizator** za zadati programski jezik, korišćenjem leksičkog analizatora iz prve laboratorijske vežbe i sintaksne tabele predstavljene matricama.

```mermaid
flowchart LR
    A["Niz tokena"] --> B["LR sintaksni analizator"]
    B --> C["Sintaksna tabela"]
    C --> D["Prihvatanje / greška"]
```

## Lab3

Zadatak je kreirati **Java CUP specifikaciju** za generisanje sintaksnog analizatora, uz korišćenje CUP-kompatibilnog JFlex analizatora. Implementirati dve verzije specifikacije: jednu bez oporavka od sintaksnih grešaka i drugu sa pravilima za prijavljivanje i oporavak od grešaka pomoću `error` simbola.

```mermaid
flowchart TD
    A["Izvorni kod"] --> B["JFlex leksički analizator"]
    B --> C["Niz tokena"]
    C --> D["Java CUP sintaksni analizator"]
    D --> E["Sintaksna analiza"]
    E --> F["Prijavljivanje i oporavak od grešaka"]
```
