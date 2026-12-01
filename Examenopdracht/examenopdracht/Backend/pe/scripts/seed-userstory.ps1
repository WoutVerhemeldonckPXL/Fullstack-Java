param(
    [string]$RecipeUrl = "http://localhost:8094",
    [string]$InventoryUrl = "http://localhost:8091",
    [string]$OrderUrl = "http://localhost:8093",
    [switch]$PlaceOrder
)

$ErrorActionPreference = "Stop"

$deliveryDate = (Get-Date).Date.AddDays(7).ToString("yyyy-MM-dd")
$recipeName = "Seed pasta pesto"

$recipe = @{
    name = $recipeName
    amountOfPersons = 4
    preparationTime = "30 min"
    date = $deliveryDate
    allergens = @("gluten", "melk")
} | ConvertTo-Json

Write-Host "Recept aanmaken: $recipeName"
$existingRecipes = Invoke-RestMethod -Method Get -Uri "$RecipeUrl/api/recipes"
if ($existingRecipes | Where-Object { $_.name -eq $recipeName }) {
    Write-Host "Recept bestaat al; bestaande data wordt gebruikt."
}
else {
    Invoke-RestMethod `
        -Method Post `
        -Uri "$RecipeUrl/api/recipes" `
        -ContentType "application/json" `
        -Body $recipe | Out-Null
}

$inventory = @{
    recipeName = $recipeName
    availablePortions = 20
} | ConvertTo-Json

Write-Host "Voorraad instellen: 20 porties"
Invoke-RestMethod `
    -Method Put `
    -Uri "$InventoryUrl/api/inventory" `
    -ContentType "application/json" `
    -Body $inventory | Out-Null

Write-Host "Seed klaar. Gebruik de Bruno-body uit scripts/bruno-order.json."

if ($PlaceOrder) {
    $order = @{
        recipeName = $recipeName
        amountOfPersons = 4
        deliverySlot = @{
            deliveryDate = $deliveryDate
            startTime = "18:00:00"
            endTime = "19:00:00"
        }
    } | ConvertTo-Json -Depth 4

    Write-Host "Bestelling plaatsen"
    Invoke-RestMethod `
        -Method Post `
        -Uri "$OrderUrl/api/orders" `
        -ContentType "application/json" `
        -Body $order
}
