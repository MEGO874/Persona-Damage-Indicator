$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $output = New-Item -ItemType Directory -Path 'dist/1.0.2/mods-by-version' -Force
    $sourceMeta = Get-Content -LiteralPath 'src/main/resources/fabric.mod.json' -Raw -Encoding UTF8 | ConvertFrom-Json
    $iconHash = (Get-FileHash -LiteralPath "src/main/resources/$($sourceMeta.icon)" -Algorithm SHA256).Hash
    foreach ($mc in '1.21.11','26.1','26.2','26.3','26.4') {
        & .\gradlew.bat "-Pmc=$mc" clean build @args
        if ($LASTEXITCODE) { throw "Build failed for $mc" }
        $file = Get-Item -LiteralPath "build/$mc/libs/persona-damage-indicator-1.0.2+mc$mc.jar"
        $jar = [IO.Compression.ZipFile]::OpenRead($file.FullName)
        try {
            $reader = [IO.StreamReader]::new($jar.GetEntry('fabric.mod.json').Open())
            try { $meta = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            if ($meta.environment -ne 'client' -or $meta.depends.minecraft -ne "=$mc" -or
                $meta.authors.Count -ne 1 -or $meta.authors[0] -cne 'Mego' -or
                $meta.description -cne $sourceMeta.description -or
                $meta.icon -cne 'assets/persona_damage_indicator/icon.png' -or
                $meta.entrypoints.client.Count -ne 1 -or
                $meta.entrypoints.client[0] -ne 'dev.mego.client.PersonaClient') {
                throw "Invalid client metadata for $mc"
            }
            foreach ($entry in 'dev/mego/client/PersonaClient.class','dev/mego/render/HudCanvas.class',
                               'assets/persona_damage_indicator/textures/ink.png',
                               'assets/persona_damage_indicator/textures/ink.png.mcmeta') {
                if (!$jar.GetEntry($entry)) { throw "Missing $entry in $mc" }
            }
            $icon = $jar.GetEntry($meta.icon).Open()
            try {
                if ((Get-FileHash -InputStream $icon -Algorithm SHA256).Hash -ne $iconHash) {
                    throw "Incorrect icon for $mc"
                }
            } finally { $icon.Dispose() }
            if ($jar.Entries.FullName -match '^(dev/(?!mego/|$)|dev/mego/test/|net/minecraft/|Ink.class|Checks.class)') {
                throw "Unexpected test or game content in $mc"
            }
        } finally { $jar.Dispose() }
        Copy-Item -LiteralPath $file.FullName -Destination $output.FullName -Force
        Write-Host "Verified client jar for $mc"
    }
} finally {
    Pop-Location
}
