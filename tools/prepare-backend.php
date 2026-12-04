<?php
$base=dirname(__DIR__, 2).'/sistemafacturacion/api';
require $base.'/vendor/autoload.php';
$app=require $base.'/bootstrap/app.php';
$app->make(Illuminate\Contracts\Console\Kernel::class)->bootstrap();
if (config('database.default') !== 'sqlite' || !str_contains(config('database.connections.sqlite.database'), '/factuflashmovil/.tools/')) throw new RuntimeException('Not isolated database');
Illuminate\Support\Facades\Artisan::call('migrate', ['--force'=>true]);
echo Illuminate\Support\Facades\Artisan::output();
$user=App\Models\User::firstOrCreate(['email'=>'mobile-test@example.test'],['name'=>'Prueba móvil','password'=>Illuminate\Support\Facades\Hash::make('Mobile-Test-2026!'),'role'=>'owner','plan_status'=>'trial']);
$user->update(['trial_expires_at'=>now()->addDays(15)]);
App\Models\Product::firstOrCreate(['user_id'=>$user->id,'name'=>'Producto de prueba móvil'],['cost_usd'=>1299.50,'stock'=>12]);
App\Models\Recipient::firstOrCreate(['user_id'=>$user->id,'name'=>'Cliente de prueba móvil'],['document_id'=>'20123456789','email'=>'cliente@example.test']);
echo "Isolated backend ready\n";
