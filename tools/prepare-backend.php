<?php
$database = getenv('DB_DATABASE') ?: '';
$normalizedDatabase = str_replace(chr(92), '/', $database);
if (!str_ends_with($normalizedDatabase, '/factuflashmovil/.tools/mobile-test.sqlite')) {
    throw new RuntimeException('La prueba se detuvo porque DB_DATABASE no apunta a la SQLite temporal.');
}

// Laravel toma estos valores al iniciar. Se fijan aquí para que el proceso de
// migración y el servidor local usen la misma base aislada de producción.
putenv('DB_CONNECTION=sqlite');
putenv('DB_DATABASE='.$database);
$_ENV['DB_CONNECTION'] = 'sqlite';
$_SERVER['DB_CONNECTION'] = 'sqlite';
$_ENV['DB_DATABASE'] = $database;
$_SERVER['DB_DATABASE'] = $database;

$base = dirname(__DIR__, 2).'/sistemafacturacion/api';
require $base.'/vendor/autoload.php';
$app = require $base.'/bootstrap/app.php';
$app->make(Illuminate\\Contracts\\Console\\Kernel::class)->bootstrap();

$connection = config('database.default');
$configuredDatabase = str_replace(chr(92), '/', (string) config('database.connections.sqlite.database'));
if ($connection !== 'sqlite' || $configuredDatabase !== $normalizedDatabase) {
    throw new RuntimeException('Base de prueba incorrecta: conexión='.$connection.'; archivo='.$configuredDatabase);
}

Illuminate\\Support\\Facades\\Artisan::call('migrate', ['--force'=>true]);
echo Illuminate\\Support\\Facades\\Artisan::output();

$user = App\\Models\\User::firstOrCreate(
    ['email'=>'mobile-test@example.test'],
    ['name'=>'Prueba móvil','password'=>Illuminate\\Support\\Facades\\Hash::make('Mobile-Test-2026!'),'role'=>'owner','plan_status'=>'trial']
);
$user->update(['trial_expires_at'=>now()->addDays(15)]);
App\\Models\\Product::firstOrCreate(['user_id'=>$user->id,'name'=>'Producto de prueba móvil'],['cost_usd'=>1299.50,'stock'=>12]);
App\\Models\\Recipient::firstOrCreate(['user_id'=>$user->id,'name'=>'Cliente de prueba móvil'],['document_id'=>'20123456789','email'=>'cliente@example.test']);
echo "Base SQLite aislada preparada\n";
