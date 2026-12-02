param(
    [Parameter(Mandatory)][string]$EventId,
    [switch]$Expired
)
$ErrorActionPreference = 'Stop'
# Local development only: fetch the debug app's Firebase Installation ID without printing it.
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
[xml]$probe = (& $adb shell run-as br.com.saviobarbearia cat shared_prefs/fcm_probe.xml) -join ''
$fid = ($probe.map.string | Where-Object name -eq 'installation_id').InnerText
if ([string]::IsNullOrWhiteSpace($fid)) { throw 'A instalação FCM ainda não foi registrada no aparelho.' }
$keyPath = [Environment]::GetEnvironmentVariable('GOOGLE_APPLICATION_CREDENTIALS', 'User')
$key = Get-Content -LiteralPath $keyPath -Raw | ConvertFrom-Json
if ($key.project_id -ne 'savio-barbearia-teste') { throw 'Projeto inesperado.' }
function To-Base64Url([byte[]]$Bytes) {
    [Convert]::ToBase64String($Bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
}
$now = [DateTimeOffset]::UtcNow
$header = To-Base64Url ([Text.Encoding]::UTF8.GetBytes('{"alg":"RS256","typ":"JWT"}'))
$claims = @{iss=$key.client_email;scope='https://www.googleapis.com/auth/firebase.messaging';aud='https://oauth2.googleapis.com/token';iat=$now.ToUnixTimeSeconds();exp=$now.AddHours(1).ToUnixTimeSeconds()} | ConvertTo-Json -Compress
$unsigned = $header + '.' + (To-Base64Url ([Text.Encoding]::UTF8.GetBytes($claims)))
$rsa = [Security.Cryptography.RSA]::Create()
try {
    $rsa.ImportFromPem($key.private_key)
    $signature = $rsa.SignData([Text.Encoding]::UTF8.GetBytes($unsigned),[Security.Cryptography.HashAlgorithmName]::SHA256,[Security.Cryptography.RSASignaturePadding]::Pkcs1)
} finally { $rsa.Dispose() }
$jwt = $unsigned + '.' + (To-Base64Url $signature)
$auth = Invoke-RestMethod -Uri 'https://oauth2.googleapis.com/token' -Method Post -Body @{grant_type='urn:ietf:params:oauth:grant-type:jwt-bearer';assertion=$jwt}
$createdAt = $now
$expiresAt = $now.AddMinutes(30)
if ($Expired) {
    $createdAt = $now.AddMinutes(-31)
    $expiresAt = $now.AddMinutes(-1)
}
$data = @{type='announcement.v1';eventId=$EventId;text='Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde.';createdAtMillis=[string]$createdAt.ToUnixTimeMilliseconds();expiresAtMillis=[string]$expiresAt.ToUnixTimeMilliseconds()}
$body = @{message=@{fid=$fid;data=$data;android=@{priority='HIGH';ttl='120s'}}} | ConvertTo-Json -Depth 6 -Compress
try {
    $response = Invoke-RestMethod -Uri 'https://fcm.googleapis.com/v1/projects/savio-barbearia-teste/messages:send' -Method Post -Headers @{Authorization=('Bearer '+$auth.access_token)} -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body))
    Write-Output "FCM aceitou o envio de $EventId. Isto ainda não confirma recebimento."
} catch {
    throw "Falha no envio FCM; HTTP $([int]$_.Exception.Response.StatusCode)."
}
