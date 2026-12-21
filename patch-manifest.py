# Aggiunge a Turni GpG: "Apri con" per i PDF e i due widget
p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf-8').read()
flt = '''
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:scheme="content" android:mimeType="application/pdf" />
            </intent-filter>
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:scheme="file" android:mimeType="application/pdf" />
            </intent-filter>
'''
rec = '''
        <receiver android:name=".SummaryWidget" android:exported="false" android:label="Turni GpG - Riepilogo mese">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/summary_widget_info" />
        </receiver>
        <receiver android:name=".Shifts2x1Widget" android:exported="false" android:label="Turni GpG - Oggi 2x1">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/shifts2x1_widget_info" />
        </receiver>
        <receiver android:name=".Shifts2x2Widget" android:exported="false" android:label="Turni GpG - Oggi 2x2">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/shifts2x2_widget_info" />
        </receiver>
        <service android:name=".ShiftsService" android:exported="false" android:permission="android.permission.BIND_REMOTEVIEWS" />
        <service android:name=".SummaryService" android:exported="false" android:permission="android.permission.BIND_REMOTEVIEWS" />
        <receiver android:name=".ShiftsWidget" android:exported="false" android:label="Turni GpG - Turni di oggi">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/shifts_widget_info" />
        </receiver>
'''
assert '</activity>' in s and '</application>' in s
if 'SummaryWidget' not in s:
    s = s.replace('</activity>', flt + '        </activity>', 1)
    s = s.replace('</application>', rec + '    </application>', 1)
open(p, 'w', encoding='utf-8').write(s)
print('manifest aggiornato')
