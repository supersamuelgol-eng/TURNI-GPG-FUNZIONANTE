# Aggiunge a TURNI GPG la voce "Apri con" per i file PDF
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
assert '</activity>' in s
s = s.replace('</activity>', flt + '        </activity>', 1)
open(p, 'w', encoding='utf-8').write(s)
print('manifest aggiornato')
