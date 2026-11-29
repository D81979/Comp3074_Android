import { useState } from 'react';
import {
  Button,
  Keyboard,
  Modal,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';

function NumberField({ label, placeholder, value, onChangeText }) {
  return (
    <View style={styles.field}>
      <Text style={styles.label}>{label}</Text>
      <TextInput
        style={styles.input}
        accessibilityLabel={label}
        placeholder={placeholder}
        placeholderTextColor="#64748b"
        keyboardType="decimal-pad"
        value={value}
        onChangeText={onChangeText}
      />
    </View>
  );
}

export default function App() {
  const [screen, setScreen] = useState('Main');
  const [drawerOpen, setDrawerOpen] = useState(false);

  const [hours, setHours] = useState('');
  const [hourlyRate, setHourlyRate] = useState('');
  const [taxRate, setTaxRate] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  function goToScreen(nextScreen) {
    setScreen(nextScreen);
    setDrawerOpen(false);
  }

  function updateField(setValue, text) {
    setValue(text);
    setResult(null);
    setError('');
  }

  function calculatePay() {
    Keyboard.dismiss();
    setResult(null);
    setError('');

    const entries = [hours.trim(), hourlyRate.trim(), taxRate.trim()];

    if (entries.some(entry => entry === '')) {
      setError('Please fill in all three fields.');
      return;
    }

    // Accept whole numbers and decimals, including values such as 0.5.
    const decimalNumber = /^(?:\d+(?:\.\d*)?|\.\d+)$/;
    if (entries.some(entry => !decimalNumber.test(entry))) {
      setError('Use zero or a positive number in each field.');
      return;
    }

    const [workedHours, rate, taxPercent] = entries.map(Number);

    if (taxPercent > 100) {
      setError('Enter a tax rate between 0 and 100.');
      return;
    }

    const regularHours = Math.min(workedHours, 40);
    const overtimeHours = Math.max(workedHours - 40, 0);

    const regularPay = regularHours * rate;
    const overtimePay = overtimeHours * rate * 1.5;
    const totalPay = regularPay + overtimePay;

    // The assignment applies tax to regular pay only.
    const tax = regularPay * (taxPercent / 100);

    if (![regularPay, overtimePay, totalPay, tax].every(Number.isFinite)) {
      setError('These numbers are too large. Please enter smaller values.');
      return;
    }

    setResult({ regularPay, overtimePay, totalPay, tax });
  }

  function openDrawer() {
    Keyboard.dismiss();
    setDrawerOpen(true);
  }

  return (
    <View style={styles.app}>
      <View style={styles.header}>
        <Pressable
          accessibilityRole="button"
          accessibilityLabel="Open navigation menu"
          onPress={openDrawer}
          style={styles.menuButton}
        >
          <Text style={styles.menuIcon}>☰</Text>
        </Pressable>

        <Text style={styles.title}>
          {screen === 'Main' ? 'Pay Calculator' : 'About'}
        </Text>
      </View>

      {screen === 'Main' ? (
        <ScrollView
          contentContainerStyle={styles.content}
          keyboardShouldPersistTaps="handled"
        >
          <NumberField
            label="Hours worked"
            placeholder="e.g. 45"
            value={hours}
            onChangeText={text => updateField(setHours, text)}
          />

          <NumberField
            label="Hourly rate ($)"
            placeholder="e.g. 20"
            value={hourlyRate}
            onChangeText={text => updateField(setHourlyRate, text)}
          />

          <NumberField
            label="Tax rate (%)"
            placeholder="e.g. 10 for 10%"
            value={taxRate}
            onChangeText={text => updateField(setTaxRate, text)}
          />

          <Button title="Calculate" onPress={calculatePay} color="#24488c" />

          {error !== '' && (
            <Text style={styles.error} accessibilityLiveRegion="polite">
              {error}
            </Text>
          )}

          {result && (
            <View style={styles.results} accessibilityLiveRegion="polite">
              <Text style={styles.sectionTitle}>Pay summary</Text>
              <Text style={styles.row}>
                Regular pay: ${result.regularPay.toFixed(2)}
              </Text>
              <Text style={styles.row}>
                Overtime pay: ${result.overtimePay.toFixed(2)}
              </Text>
              <Text style={styles.row}>
                Total pay: ${result.totalPay.toFixed(2)}
              </Text>
              <Text style={styles.row}>
                Tax: ${result.tax.toFixed(2)}
              </Text>
            </View>
          )}
        </ScrollView>
      ) : (
        <ScrollView contentContainerStyle={styles.content}>
          <Text style={styles.sectionTitle}>Student information</Text>
          <Text style={styles.row}>Full name: Disha Padsala</Text>
          <Text style={styles.row}>Student ID: 101581979</Text>

          <View style={styles.backButton}>
            <Button
              title="Back to Main"
              color="#24488c"
              onPress={() => goToScreen('Main')}
            />
          </View>
        </ScrollView>
      )}

      <Modal
        visible={drawerOpen}
        transparent
        animationType="fade"
        onRequestClose={() => setDrawerOpen(false)}
      >
        <View style={styles.drawerOverlay}>
          <View style={styles.drawer}>
            <Text style={styles.sectionTitle}>Menu</Text>

            {['Main', 'About'].map(item => (
              <Pressable
                key={item}
                accessibilityRole="button"
                accessibilityState={{ selected: screen === item }}
                style={[
                  styles.drawerItem,
                  screen === item && styles.selectedItem,
                ]}
                onPress={() => goToScreen(item)}
              >
                <Text style={styles.drawerText}>{item}</Text>
              </Pressable>
            ))}
          </View>

          <Pressable
            style={styles.backdrop}
            accessibilityRole="button"
            accessibilityLabel="Close navigation menu"
            onPress={() => setDrawerOpen(false)}
          />
        </View>
      </Modal>
    </View>
  );
}

const styles = StyleSheet.create({
  app: {
    flex: 1,
    backgroundColor: '#ffffff',
    paddingTop: 44,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#dbe2ea',
  },
  menuButton: {
    width: 48,
    height: 48,
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: 8,
  },
  menuIcon: {
    fontSize: 26,
    color: '#172554',
  },
  title: {
    fontSize: 26,
    fontWeight: 'bold',
    color: '#172554',
  },
  content: {
    padding: 24,
    paddingBottom: 48,
  },
  field: {
    marginBottom: 18,
  },
  label: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1f2937',
    marginBottom: 6,
  },
  input: {
    borderWidth: 1,
    borderColor: '#64748b',
    borderRadius: 8,
    padding: 12,
    fontSize: 18,
    color: '#111827',
  },
  error: {
    marginTop: 16,
    fontSize: 16,
    color: '#a51d22',
  },
  results: {
    marginTop: 24,
    padding: 16,
    backgroundColor: '#f0f4fb',
    borderRadius: 8,
  },
  sectionTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#172554',
    marginBottom: 12,
  },
  row: {
    fontSize: 17,
    color: '#1f2937',
    marginBottom: 8,
  },
  backButton: {
    marginTop: 16,
  },
  drawerOverlay: {
    flex: 1,
    flexDirection: 'row',
    backgroundColor: 'rgba(0, 0, 0, 0.35)',
  },
  drawer: {
    width: '72%',
    maxWidth: 320,
    backgroundColor: '#ffffff',
    paddingTop: 52,
    paddingHorizontal: 20,
  },
  drawerItem: {
    padding: 14,
    borderRadius: 8,
    marginBottom: 6,
  },
  selectedItem: {
    backgroundColor: '#e5edfa',
  },
  drawerText: {
    fontSize: 18,
    color: '#172554',
  },
  backdrop: {
    flex: 1,
  },
});