**Del 1**

**1:** 
Enkelt uttryckt så funkar MainController som en slags knytpunkt mellan modellen,
vyn och de olika tjänsterna. Genom @GetMapping så kopplar den ihop rätt vy med
rätt url så att användaren får upp rätt vy beroende på vad de matar in. Den kör
också tjänsternas metoder inom varje mapping för att sedan föra över den data
den får ut till modellen. I exemplet ”/helloworld” ser MainController till att
attributet ”message” är tillgängligt för modellen och sedan kan användas i vyn.
Så controllern både kopplar en vy till en adress, genererar data från olika
tjänster och gör den datan tillgänglig för modellen kopplad till vyn som
attribut.


**2:** 
Ett par saker sticker ut som väldigt användbara:
- Range expressions: En hel del av innehållet i TheaterService skulle vara
  betydligt mer krångligt i Java när man behöver kontrollera saker som rader med
  en kombination av tecken och siffror. Det blir oerhört mycket smidigare i
  Kotlin där man bara kan definiera en range, även om det är i bokstäver och
  låta funktionen arbeta med den. Jag kan tänka mig att det är speciellt
  användbart i tjänster som exempelvis ska räkna ut priset på något utifrån
  prisklasser, kategorier av grupper det är någon form av rea på och liknande.
- Enklare klasser: Förutom att den primära konstruktorn kan vara ”inbyggd” i en
  klass så behöver man inte heller spendera en massa tid på att skriva getters
  och setters i varje klass. I projekt där man behöver skriva många domänklasser
  kan det spara betydligt på tiden.
- Mer kortfattat i allmänhet: Ett gäng av Kotlins egenskaper gör också att koden
  blir kortare i allmänhet, som att var/val i viss utsträckning själva kan känna
  av vilka datatyp som matas in, att funktioner kan skrivas mer kortfattat och
  liknande. Det sparar in tid i allmänhet vilket underlättar om man behöver
  skriva väldigt mycket mindre kod.


**3a:** 
Det huvudsakliga problemet med koden som jag först skrev den är att den bara
loopar igenom platserna tills den hittar rätt kombination av rad och nummer. Det
funkar fint så länge kombinationen av rad och nummer faktiskt existerar, men om
en plats som inte finns matas in så returnerar inte funktionen ett värde.

**b:** 
För att korrigera det så ändrade jag funktionen så att den returnerar en Seat
vars värde kan vara null. Om den loopar igenom listan av platser utan att hitta
rätt plats så kommer den returnera variabeln emptySeat som har värdet null.

**c:** 
I den ursprungliga koden för uppgiften så returnerade funktionen isSeatFree
alltid true oavsett vad man matade in, så för att testa find modifierade jag den
så att den faktiskt söker av bland platserna. Här behövde jag se till att den
Seat som funktionen fick ut genom att kalla på find också var kapabel att ha
värdet null för att inte få felmeddelanden eftersom jag annars skulle riskera
att ge en variabel värdet null utan att vara nullable. Inga andra funktioner
använde sig lyckligtvis av find, annars hade jag behövt anpassa dem också så att
datatyperna matchar.

**d:** 
Den berörda koden i mainController behövde också anpassas för att hantera en
boolean korrekt, så i den nya versionen förbättrade jag koden så att controllern
korrekt anropar isSeatFree och sedan skickar attributet ”message” till modellen
och varierar texten i attributet beroende på om platsen existerar eller inte.

Koden efter ändringar:

    fun find(row: Char, num:Int) :Seat?{
        for(seat: Seat in hiddenSeats){
            if(seat.row == row && seat.num == num){
                return seat
            }
        }
        val emptySeat: Seat? = null
        return emptySeat
    }

    @PostMapping("/checkAvailability")
    fun checkAvailableSeat(@ModelAttribute("bean") bean: CheckAvailabiltyBackingBean,
                        model: Model): String{
        if(booking.isSeatFree(bean.selectedSeatRow, bean.selectedSeatNum)){
            bean.result = "Seat available"
        }
        else{
            bean.result = "Seat not available"
        }
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @Service
    class BookingService {
        fun isSeatFree(row: Char, num: Int) : Boolean {
            val checkSeat : Seat? = TheaterService().find(row, num)
            if(checkSeat != null){
                return true
            }
            else{
                return false
            }
        }
    }

**Del 2**

**1:** 
Både Hibernate JPA och Entities hanterar kommunikationen mellan programmet och
databasen så att Spring Boot kan använda sig av objekt istället för att behöva
ställa en massa SQL-frågor. Ett JPA Repository är ett interface som redan kommer
med en stor del ”inbyggda” funktioner för att skicka, efterfråga och ändra data
i databasen. En entity är ett objekt som överensstämmer med en rad av en tabell
i databasen och har JPA-baserade annotationer (@Entity, @GeneratedValue, etc)
som beskriver dess primärnyckel, tabellnamn, fältnamn, etc. Den går sedan via
ett JPA-repository som kombinerar det med vilka instruktioner som nu finns i
programmet och för vidare det till Hibernate som gör större delen av grovjobbet
med att kommunicera och skicka rätt kommandon till databasen.

**2:**
- Nullable (som markeras med ett ? efter datatypen) är variabler som kan ha
  värdet null, medan non-nullable inte kan ha det och behöver initialiseras med
  ett faktiskt värde för att inte generera fel. Standard i Kotlin är att en
  variabel inte kan ha värdet null om man inte specifikt tillåter det.
- I fallet med ett databas-id så behöver det vara null eftersom databasen själv
  sätter värdet så att det alltid är ett högre än den tidigare radens värde.
  Skulle det sättas via programmet så skulle det snabbt bli fel om databasen
  redan har existerande fält. Genom att sätta det till null så sköter databasen
  att id har rätt värde.
- Man kan kontrollera för värdet innan man använder variabeln till något. Ett
  exempel från programmet:

      @Service
          class BookingService(repository: SeatRepository) {
              fun isSeatFree(row: Char, num: Int, repository: SeatRepository) : Boolean {
                  val checkSeat : Seat = TheaterService(repository).find(row, num)
                  if(checkSeat != null){
                      return true
                  }
                  else{
                      return false
                  }
              }
          }

I det här fallet innebär null att den eftersökta platsen inte är ledig och
metoden använder inte checkSeat till något annat än att kontrollera om den är
null eller inte och returnera en Boolean. I andra fall kan man lägga in en
if-sats för att kontrollera om en variabel är null och exempelvis skicka ett
felmeddelande istället för att använda sig av den.

**3:**
Enkelt uttryckt så är metodens syfte att fylla tabellen med data eftersom den,
så som programmet är skrivet, är tom i grunden. Steg för steg går det till så
här:
- Informationen om platserna kommer från variabeln seats i theaterService. När
  tjänsten initieras loopar den igenom bokstäverna i alfabetisk ordning från ”A”
  till ”O” och för varje bokstav loopar den igenom siffror mellan 1-36 i
  stigande ordning. För varje kombination av siffror och bokstav genereras ett
  objekt av typen Seat där värden som beskrivning, pris och liknande sätts
  utifrån de andra metoderna i theaterService baserat på kombinationen av rad
  och nummer. Därefter läggs varje plats till i en privat lista, hiddenSeats.
  När en annan del av programmet begär att få tillgång till seats så skapas en
  kopia av hiddenSeats som dock inte är förändringsbar, vilket innehåller alla
  platser.
- saveAll lägger till alla objekt till databasen från en iterabel (exempelvis
  listor, sets eller liknande där man kan köra for-loopar). Jämfört med save som
  bara lägger till ett objekt.
- Efter att seatRepository tagit emot seats så loopar den i praktiken igenom den
  och skapar instruktioner för att göra en insert av varje objekt, vilket sedan
  skickas vidare till Hibernate som ger SQL-kommandon till databasen. Utifrån
  inställningarna vi valt så sparas informationen lokalt på en databasfil som
  programmet sedan använder nästa gång det startas upp för att läsa in samma
  data, men det beror på vilken datasource man valt hur (eller om) datan sparas
  mellan olika sessioner.
- Den kallar på en annan funktion från MainController med den model som finns i
  den egna metoden som parameter. Den omdirigerar användaren till startsidan för
  bokningssystemet och lägger till CheckAvailabilityBackingBean till modellen
  som senare används för att kontrollera om en viss plats är ledig.

**4:**
Här är ett exempel på en metod som returnerar en lista på alla platser på rad ”A”:

    fun findAllByRow(row: Char = 'A'): MutableList<Seat>

Metoden kan självklart modifieras för att täcka vilken rad som helst, eller helt
utelämna radens bokstav för att låta programmet mata in det själv.
JPA Repository har vissa ”inbyggda” funktioner och känner av specifika kommandon
som används i namnet på metoden. Exempelvis ger ”FindAll” en lista på alla
objekt i tabellen och ”FindBy” ger objekt som har ett specifikt fält som
överensstämmer med värdet som matas in i metoden. Ytterligare ord kan läggas
till som ”and” om man vill att objektet som returneras ska ha mer än ett fält
som matchar inmatade värden, etc.

**5:**
Det finns ett par anledningar till att data class inte är så lämplig som entity.
Dels så genererar den metoder som inte fungerar överdrivet bra med JPA. Eftersom
en entity oftast har åtminstone ett genererat värde som inte existerar förrän
objektet skickats till databasen så fungerar exempelvis inte den rätt enkla
equals() som en data class implementerar automatiskt. Samma problem uppstår med
hashcode(). Data class enkla implementering gör att två identiska entity-objekt
kommer att ha helt olika haskoder eftersom de åtminstone har ett genererat värde
som förändras när de läggs in i databasen. Ett annat problem är att en entity
behöver ha en konstruktor utan argument, men en data class har alltid en
primärkonstruktor med krav på parametrar.

**6:**
Annoteringen @Id sätts över fältet som är tabellens primärnyckel, medan
@GeneratedValue markerar att värdet genereras automatiskt och hur. IDENTITY
innebär att ett nytt värde genereras när raden läggs till i databasen. Med
inställningarna som vi har i programmet så har id värdet null tills
entity-objektet läggs till i databasen, då får det ett värde baserat på
primärnyckeln i den föregående raden.
Id kan vara null eftersom en variabel i Kotlin som markeras med ett ”?” efter
datatypen är nullable. I normala fall kan variabler inte ha värdet null, men
genom att specifikt markera det så tillåter programmet det.
