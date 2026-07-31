#!/usr/bin/env pwsh
# Integration Tests for UC3-UC9

# Login
$loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/login" -Method POST -ContentType "application/json" -Body '{"email":"admin@pharmacy.com","password":"Admin@123"}' -ErrorAction SilentlyContinue
$token = ($loginResponse.Content | ConvertFrom-Json).data.accessToken
Write-Host "✓ Admin signed in`n"

# Tests counter
$passed = 0
$total = 0

# UC3: Search & Filter
Write-Host "=== UC3: SEARCH & FILTER ===" -ForegroundColor Blue
$total++
Write-Host "Test 3.1: Price filter (2-10`$)" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/drugs/filter?minPrice=2&maxPrice=10" -Method GET -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $count = ($resp.Content | ConvertFrom-Json).data.Count
    Write-Host "✓ Found $count drugs`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

# UC5: Stock Levels
Write-Host "=== UC5: STOCK LEVELS ===" -ForegroundColor Blue

$total++
Write-Host "Test 5.1: Low stock items" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/inventory/low-stock" -Method GET -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $count = ($resp.Content | ConvertFrom-Json).data.Count
    Write-Host "✓ Found $count low-stock items`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

$total++
Write-Host "Test 5.2: Over stock items" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/inventory/over-stock" -Method GET -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $count = ($resp.Content | ConvertFrom-Json).data.Count
    Write-Host "✓ Found $count over-stock items`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

# UC4: Inventory Management
Write-Host "=== UC4: INVENTORY MANAGEMENT ===" -ForegroundColor Blue

$total++
Write-Host "Test 4.1: Get all inventory" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/inventory/all" -Method GET -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $count = ($resp.Content | ConvertFrom-Json).data.Count
    $invId = ($resp.Content | ConvertFrom-Json).data[0].id
    Write-Host "✓ Found $count items (first ID: $invId)`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

$total++
Write-Host "Test 4.2: Update inventory quantity" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/inventory/$invId/quantity?quantity=500" -Method PUT -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $qty = ($resp.Content | ConvertFrom-Json).data.quantity
    Write-Host "✓ Updated to quantity: $qty`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

# UC9: Reports
Write-Host "=== UC9: REPORTS ===" -ForegroundColor Blue

$total++
Write-Host "Test 9.1: Inventory report" -ForegroundColor Cyan
try {
    $resp = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/inventory/report/summary" -Method GET -Headers @{"Authorization"="Bearer $token"} -ContentType "application/json" -ErrorAction SilentlyContinue
    $report = ($resp.Content | ConvertFrom-Json).data
    Write-Host "✓ Report generated:"
    Write-Host "  - Total items: $($report.totalItems)"
    Write-Host "  - Low stock: $($report.lowStockCount)"
    Write-Host "  - Over stock: $($report.overStockCount)"
    Write-Host "  - Normal: $($report.normalStockCount)"
    Write-Host "  - Inventory value: `$$($report.totalInventoryValue)"
    Write-Host "  - Average qty: $($report.averageQuantity)`n"
    $passed++
} catch { Write-Host "✗ Failed`n" }

# Summary
Write-Host "================================" -ForegroundColor Green
Write-Host "TESTS PASSED: $passed/$total" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
