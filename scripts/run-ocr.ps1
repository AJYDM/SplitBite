$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$service = Join-Path $root "splitbite-ocr-service\server.py"

Start-Process `
  -FilePath "python" `
  -ArgumentList @($service) `
  -WorkingDirectory (Join-Path $root "splitbite-ocr-service") `
  -RedirectStandardOutput (Join-Path $root "splitbite-ocr-service\ocr.out.log") `
  -RedirectStandardError (Join-Path $root "splitbite-ocr-service\ocr.err.log") `
  -WindowStyle Hidden

Start-Sleep -Seconds 1
Write-Host "OCR adapter: http://localhost:8866/ocr"
