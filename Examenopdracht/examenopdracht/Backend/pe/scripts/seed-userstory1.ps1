param(
    [string]$RecipeUrl = "http://localhost:8094"
)

$ErrorActionPreference = "Stop"

# Bepaal de maandag van de huidige week (zondag = 0 in .NET DayOfWeek, dus 6 dagen terug)
$today = (Get-Date).Date
$daysSinceMonday = ([int]$today.DayOfWeek + 6) % 7
$monday = $today.AddDays(-$daysSinceMonday)

# Kies een datum binnen de huidige week (bijv. vandaag, of $monday / $monday.AddDays(2))
$thisWeekDate = $today.ToString("yyyy-MM-dd")

$recipesToSeed = @(
    @{
        name = "Weekrecept pasta pesto"
        amountOfPersons = 4
        preparationTime = "30 min"
        date = $thisWeekDate
        allergens = @("gluten", "melk")
    }
    @{
        name = "Weekrecept tomatensoep"
        amountOfPersons = 2
        preparationTime = "25 min"
        date = $monday.ToString("yyyy-MM-dd")
        allergens = @("selderij")
    }
)

$existingRecipes = Invoke-RestMethod -Method Get -Uri "$RecipeUrl/api/recipes"

foreach ($recipe in $recipesToSeed) {
    if ($existingRecipes | Where-Object { $_.name -eq $recipe.name }) {
        Write-Host "Recept bestaat al: $($recipe.name) ($($recipe.date))"
    }
    else {
        Write-Host "Recept aanmaken: $($recipe.name) op datum $($recipe.date)"
        $body = $recipe | ConvertTo-Json
        Invoke-RestMethod `
            -Method Post `
            -Uri "$RecipeUrl/api/recipes" `
            -ContentType "application/json" `
            -Body $body | Out-Null
    }
}

Write-Host "Klaar. Je kunt nu GET $RecipeUrl/api/recipes/this-week testen."