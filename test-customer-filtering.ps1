# Test Customer Filtering for UC3

`$baseUrl = "http://localhost:8080/api/v1"
`$adminEmail = "admin@pharmacy.com"
`$adminPassword = "Admin@123"

# Login as admin
Write-Host "Step 1: Admin Login..." -ForegroundColor Yellow
`$loginResponse = Invoke-WebRequest -Uri "`$baseUrl/auth/login" `
  -Method Post `
  -ContentType "application/json" `
  -Body @{
    email = `$adminEmail
    password = `$adminPassword
  } | ConvertFrom-Json

`$token = `$loginResponse.token
Write-Host "Admin logged in" -ForegroundColor Green

# Get all inventory
Write-Host "`nStep 2: Getting inventory..." -ForegroundColor Yellow
`$allInventory = Invoke-WebRequest -Uri "`$baseUrl/inventory?page=0&size=100" `
  -Headers @{ Authorization = "Bearer `$token" } | ConvertFrom-Json

Write-Host "Total items: $(`$allInventory.content.Length)" -ForegroundColor Green

# Test filter: PRICE 2-10
Write-Host "`nStep 3: Price Filter (2-10)..." -ForegroundColor Yellow
`$filteredByPrice = `$allInventory.content | Where-Object {
  `$price = if (`$_.drugPrice -is [string]) { [decimal]`$_.drugPrice } else { `$_.drugPrice }
  `$price -ge 2 -and `$price -le 10
}
Write-Host "Items: $(`$filteredByPrice.Length)" -ForegroundColor Green

# Summary
Write-Host "`nAll filter tests completed!" -ForegroundColor Green
