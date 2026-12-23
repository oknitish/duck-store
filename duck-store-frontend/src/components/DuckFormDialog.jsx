import { useState } from 'react';
import {
    Alert, Box, Button, Dialog, DialogActions, DialogContent,
    DialogTitle, MenuItem, Stack, TextField
} from '@mui/material';

import { DUCK_COLORS, DUCK_SIZES } from '../constants/duckConstants';

export default function DuckFormDialog({ duck, onClose, onSave }) {
    const isEdit = Boolean(duck);

    const [form, setForm] = useState({
        color: duck?.color ?? '',
        size: duck?.size ?? '',
        price: duck ? String(duck.price) : '',
        quantity: duck ? String(duck.quantity) : ''
    });

    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

    const handleChange = (event) => {
        const { name, value } = event.target;
        setForm((previous) => ({ ...previous, [name]: value }));
        setError('');
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (saving) return;

        const price = Number(form.price);
        const quantity = Number(form.quantity);
        const minimumQuantity = isEdit ? 0 : 1;

        if (!form.color || !form.size) {
            setError('Please select color and size.');
            return;
        }

        if (!/^\d{1,10}(\.\d{1,2})?$/.test(form.price) || price <= 0) {
            setError('Enter a valid positive price with up to two decimal places.');
            return;
        }

        if (!/^\d+$/.test(form.quantity) || !Number.isInteger(quantity)
                || quantity < minimumQuantity || quantity > 2147483647) {
            setError(`Quantity must be a whole number between ${minimumQuantity} and 2147483647.`);
            return;
        }

        setSaving(true);
        setError('');

        try {
            const payload = isEdit
                ? { price, quantity }
                : { color: form.color, size: form.size, price, quantity };

            await onSave(payload);
            onClose();

        } catch (err) {
            const status = err.response?.status;

            if (status === 409) {
                setError(err.response?.data?.message || (isEdit
                    ? 'An active duck with this color, size and price already exists.'
                    : 'Addition conflicts with inventory constraints.'));
            } else if (status === 404 && isEdit) {
                setError('This duck is no longer available.');
            } else {
                setError(err.response?.data?.message ||
                    `Unable to ${isEdit ? 'update' : 'add'} duck.`);
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <Dialog open onClose={saving ? undefined : onClose} fullWidth maxWidth="xs"
            aria-labelledby="duck-form-title">
            <DialogTitle id="duck-form-title" sx={{ fontWeight: 700 }}>
                {isEdit ? 'Edit Duck' : 'Add Duck'}
            </DialogTitle>

            <Box component="form" onSubmit={handleSubmit}>
                <DialogContent dividers>
                    <Stack spacing={3}>

                        {error && <Alert severity="error">{error}</Alert>}

                        <TextField select label="Color" name="color"
                            value={form.color} onChange={handleChange}
                            required disabled={isEdit || saving}>

                            {DUCK_COLORS.map((color) => (
                                <MenuItem key={color} value={color}>{color}</MenuItem>
                            ))}
                        </TextField>

                        <TextField select label="Size" name="size"
                            value={form.size} onChange={handleChange}
                            required disabled={isEdit || saving}>

                            {DUCK_SIZES.map((size) => (
                                <MenuItem key={size} value={size}>{size}</MenuItem>
                            ))}
                        </TextField>

                        <TextField label="Unit Price (USD)" name="price"
                            value={form.price} onChange={handleChange}
                            required disabled={saving}
                            slotProps={{ htmlInput: { inputMode: 'decimal' } }} />

                        <TextField label="Quantity" name="quantity"
                            value={form.quantity} onChange={handleChange}
                            required disabled={saving}
                            slotProps={{ htmlInput: { inputMode: 'numeric' } }} />

                    </Stack>
                </DialogContent>

                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={onClose} disabled={saving}>
                        Cancel
                    </Button>

                    <Button type="submit" variant="contained" disabled={saving}>
                        {saving ? 'Saving...' : isEdit ? 'Save Changes' : 'Add Duck'}
                    </Button>
                </DialogActions>
            </Box>
        </Dialog>
    );
}