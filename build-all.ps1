$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $output = New-Item -ItemType Directory -Path 'dist/1.0.1/mods-by-version' -Force
    foreach ($mc in '1.21.11','26.1','26.2','26.3','26.4') {
        & .\gradlew.bat "-Pmc=$mc" build @args
        if ($LASTEXITCODE) { throw "Build failed for $mc" }
        $file = Get-Item -LiteralPath "build/$mc/libs/persona-damage-indicator-1.0.1+mc$mc.jar"
        $jar = [IO.Compression.ZipFile]::OpenRead($file.FullName)
        try {
            $reader = [IO.StreamReader]::new($jar.GetEntry('fabric.mod.json').Open())
            try { $meta = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            if ($meta.environment -ne 'client' -or $meta.depends.minecraft -ne "=$mc" -or
                $meta.entrypoints.client.Count -ne 1 -or
                $meta.entrypoints.client[0] -ne 'dev.persona.client.PersonaClient') {
                throw "Invalid client metadata for $mc"
            }
            foreach ($entry in 'dev/persona/client/PersonaClient.class','dev/persona/render/HudCanvas.class',
                               'assets/persona_damage_indicator/textures/ink.png',
                               'assets/persona_damage_indicator/textures/ink.png.mcmeta') {
                if (!$jar.GetEntry($entry)) { throw "Missing $entry in $mc" }
            }
            if ($jar.Entries.FullName -match '^(dev/persona/test/|net/minecraft/|Ink.class|Checks.class)') {
                throw "Unexpected test or game content in $mc"
            }
        } finally { $jar.Dispose() }
        Copy-Item -LiteralPath $file.FullName -Destination $output.FullName -Force
        Write-Host "Verified client jar for $mc"
    }
} finally {
    Pop-Location
}
