# Script pentru gasirea IP-ului Wi-Fi pentru dispozitive fizice Android
# Autor: Assistant
# Data: 2025-09-07

Write-Host "Cautand IP-ul Wi-Fi..." -ForegroundColor Yellow

# Obtine toate IP-urile
$ipAddresses = ipconfig | Select-String "IPv4 Address" | ForEach-Object { 
    ($_ -split ":")[1].Trim() 
}

Write-Host "`nIP-uri gasite:" -ForegroundColor Cyan
$localIP = $null
foreach ($ip in $ipAddresses) {
    if ($ip -match "^192\.168\." -or $ip -match "^10\.") {
        Write-Host "  $ip (Retea locala - FOLOSESTE ACESTA)" -ForegroundColor Green
        $localIP = $ip
    } elseif ($ip -match "^169\.254\.") {
        Write-Host "  $ip (Autoconfigurat - NU folosi)" -ForegroundColor Red
    } else {
        Write-Host "  $ip (VPN/Extern - NU folosi pentru local)" -ForegroundColor Yellow
    }
}

if ($localIP) {
    Write-Host "`nIP-ul actual al PC-ului:" -ForegroundColor Green
    Write-Host "$localIP" -ForegroundColor White -BackgroundColor DarkGreen
    
    Write-Host "`nTest URL in browser pe telefon:" -ForegroundColor Cyan
    $testUrl = "http://$localIP" + ":8080/api/test"
    Write-Host $testUrl -ForegroundColor White -BackgroundColor DarkBlue
    
    Write-Host "`nBUNA VESTIRE: Nu mai trebuie sa editezi nimic manual!" -ForegroundColor Green -BackgroundColor Black
    Write-Host "Aplicatia detecteaza automat IP-ul computerului pe dispozitive fizice!" -ForegroundColor Yellow
    
    # Testeaza daca backend-ul ruleaza
    Write-Host "`nTestez backend-ul..." -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/api/test" -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host "Backend ruleaza - poti configura telefonul!" -ForegroundColor Green
        }
    } catch {
        Write-Host "Backend-ul NU ruleaza - porneste-l mai intai cu:" -ForegroundColor Red
        Write-Host "cd camin-backend && mvn spring-boot:run" -ForegroundColor Yellow
    }
} else {
    Write-Host "`nNu s-a gasit IP local valid!" -ForegroundColor Red
    Write-Host "Asigura-te ca esti conectat la Wi-Fi" -ForegroundColor Yellow
}

Write-Host "`nPASI urmatori (SIMPLIFICATI!):" -ForegroundColor Magenta
Write-Host "1. Build -> Clean Project in Android Studio" -ForegroundColor White  
Write-Host "2. Build -> Rebuild Project" -ForegroundColor White
Write-Host "3. Instaleaza pe emulator si/sau telefon fizic" -ForegroundColor White
Write-Host "4. Aplicatia va detecta automat tipul de dispozitiv si IP-ul corect!" -ForegroundColor Yellow
Write-Host "`nNU MAI TREBUIE SA EDITEZI CONSTANTS.JAVA!" -ForegroundColor Green -BackgroundColor Black