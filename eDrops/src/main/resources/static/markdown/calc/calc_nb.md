Slik gjør du for å regne.

Det enkleste er bare å trykke «Beregne» i eksemplet for løsning av en annengradslikning.
I spørsmålstegn-knappen finner du en oversikt over tilgjengelige matematiske symboler, funksjoner, konstanter og predefinerte variabler.

- **Formler:** Du kan ha flere. En variabel tilordnes ett resultat som kan brukes i etterfølgende formler.
- **Kommandoer:** Er alltid på toppnivå i et uttrykk. Returnerer alltid et resultat. Kan også styre programflyten.
- **Variabler:** Bruk de predefinerte variablene (res viser siste resultat), eller definer dine egne før likhetstegnet.
- **Skilletegn:** Bruk alltid `;` mellom uttrykk og mellom funksjonsparametre.
- **Linjeskift og kommentarer:** Kalkulatoren bryr seg ikke om linjeskift, og du kan legge inn kommentarer i koden.
- **Løkker:** Alt mellom repeat; og until(boolsk uttrykk); repeteres. 
- **Tabellvisning:** Print kommandoen med variabelt antall parametre gir tabellvisning under input feltet.
- **Resultater:** Alle beregnede variabelverdier vises nederst. 

Det anbefales å bruke kopier og lim inn med en enkel teksteditor.
All inndata og alle beregninger går tapt når økten utløper eller du forlater siden.
Du kan bruke samme teknikk for å kopiere fra resultatene tilbake til inndatafeltet.
Husk at alt enten er funksjoner eller enkle variabeltilordninger.
Kalkulatoren er en flyttallskalkulator, også for boolske uttrykk ( false = 0, true = 1).
Tabellvisning klarer ikke å plukke opp om det er en boolsk variabel, men variabelvisningen gjør det.  

Du har likevel tilgang til logiske operasjoner som returnerer true (1) eller false (0).
Du kan regne videre med true og false som om de var vanlige tall.
De enkle antagelsene er at >=0.5 er true, og <0.5 eller NaN er false.
Når verdier lagres i en boolsk variabel, normaliseres de til 0 og 1.
Retur typen av utrykket definer variabel typen (Boolean eller Double) ved visning.  

Du kan bruke norsk `,` eller engelsk `.` som desimal separator.
Implisitt multiplikasjon er tillatt i noen vanlige tilfeller.

**Negative tall kan ikke ha mellomrom etter minus.**

Tips: `select (x > 0 ; sin(x); cos(x));`
Select funksjonen er måten du kan få betinget beregning på.

**Husk å avslutte hvert uttrykk med semikolon.**

Uten semikolon tolkes separate uttrykk som ett samlet uttrykk.
Trigonometriske funksjoner bruker radianer som standard, men kan settes til grader med radians variabelen.

```
radians = false;
sin(90)
```

Uten semikolonet tolkes dette som `radians = false * sin(90)`,
noe som tilordner 0 (false) til radians i stedet for å beregne sin(90) i grader.

Tabellvisning på skjerm (Se også mal for bil bremselengde): 
```
x = 0;
print("x";"y";"note");
repeat;
   x=x+1;
   y=x^2;
   if (y > 10);
      print(x;y;"large");
   else;
      print(x;y;"small");
   endif;
until(x >= 5);
```
Eksemplet viser også noen kontroll flyt kommandoer.  

### Om kalkulatoren

Deler:
- Preparse: Enkle syntaks-sjekker og tokenisering
- Parse: Omorganisering av tokens ved hjelp av en rekursiv parser til en instruksjonsliste for RPN, inkludert kontrollstrukturer. 
- Beregne: Utføre RPN-beregninger på stakken ved hjelp av RPN-instruksjonslisten
- Variable: Du kan bruke flyttalls-variable i parser og beregning
- Tavle: En digital tavle der fleruttrykk beregnes i sekvens, inkludert enkle løkker. 
- Resultater: Visning av variabler med beregnede verdier fra tavla, og tabellvisning fra print-kommandoer.

Parseren returnerer en kompilert liste med tokens som skal brukes til påfølgende beregninger.
Dette gir grunnlaget for repeterbare beregninger uten ny parsing av matematiske formler.
Med repeterbare beregninger er det lett å utvide med grafikk; inkludert tidsbaserte simuleringer basert på fysiske lover.
Resultat lagres bare midlertidig og ikke i noen database.
Jeg kaller dette enkle skriptspråket for Ask, 
navngitt etter den norske skogkatt arkitekten som sitter på kontorstolen ved siden av meg.
