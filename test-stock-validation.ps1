# Test Stock Validation
Write-Host "===== STOCK VALIDATION TEST =====" -ForegroundColor Cyan

$baseUrl = "http://localhost:8080/api/v1"

# 1. Login as customer
Write-Host "`nStep 1: Customer Login..." -ForegroundColor Yellow
$loginBody = @{
  email = "customer@pharmacy.com"
  password = "Customer@123"
} | ConvertTo-Json

$loginResp = curl -s -X POST "$baseUrl/auth/login" `
  -H "Content-Type: application/json" `
  -d $loginBody | ConvertFrom-Json

$token = $loginResp.data.accessToken
$userId = $loginResp.data.userId
Write-Host "✓ Customer logged in (ID: $userId)" -ForegroundColor Green

# 2. Get inventory to check available quantity
Write-Host "`nStep 2: Checking inventory..." -ForegroundColor Yellow
$invResp = curl -s "$baseUrl/inventory/all" `
  -H "Authorization: Bearer $token" | ConvertFrom-Json

$firstItem = $invResp.data[0]
$availableQty = $firstItem.quantity
$drugId = $firstItem.drugId
$drugName = $firstItem.drugName

Write-Host "Drug: $drugName" -ForegroundColor Cyan
Write-Host "Available: $availableQty units" -ForegroundColor Green

# 3. Test VALID order (within limits)
Write-Host "`nStep 3: Creating VALID order (qty: 1, available: $availableQty)..." -ForegroundColor Yellow
$validOrder = @{
  items = @(
    @{
      drugId = $drugId
      quantity = 1
      unitPrice = 10.00
    }
  )
  notes = "Test valid order"
} | ConvertTo-Json

$validResp = curl -s -X POST "$baseUrl/orders/create" `
  -H "Authorization: Bearer $token" `
  -H "Content-Type: application/json" `
  -d $validOrder | ConvertFrom-Json

if ($validResp.success) {
  Write-Host "✓ Valid order created successfully (ID: $($validResp.data.id))" -ForegroundColor Green
} else {
  Write-Host "✗ Valid order failed: $($validResp.message)" -ForegroundColor Red
}

# 4. Test INVALID order (exceeds limits)
Write-Host "`nStep 4: Creating INVALID order (qty: $($availableQty + 10), available: $availableQty)..." -ForegroundColor Yellow
$invalidOrder = @{
  items = @(
    @{
      drugId = $drugId
      quantity = $availableQty + 10
      unitPrice = 10.00
    }
  )
  notes = "Test invalid order - should fail"
} | ConvertTo-Json

$invalidResp = curl -s -X POST "$baseUrl/orders/create" `
  -H "Authorization: Bearer $token" `
  -H "Content-Type: application/json" `
  -d $invalidOrder | ConvertFrom-Json

if ($invalidResp.success) {
  Write-Host "✗ PROBLEM: Invalid order was accepted! Should have been rejected!" -ForegroundColor Red
} else {
  Write-Host "✓ Invalid order correctly rejected" -ForegroundColor Green
  Write-Host "   Error: $($invalidResp.message)" -ForegroundColor Cyan
}

Write-Host "`n===== TEST COMPLETE =====" -ForegroundColor Cyan
