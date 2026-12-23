import { useState } from 'react';
import {
    Alert, Box, Button, Dialog, DialogActions,
    DialogContent, DialogTitle, Typography, Stack
} from '@mui/material';

import DeleteOutlineIcon from '@mui/icons-material/DeleteOutlined';

export default function DeleteConfirmDialog({ duck, onClose, onConfirm }) {
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState('');

    const handleDelete = async () => {
        if (deleting) return;

        setDeleting(true);
        setError('');

        try {
            await onConfirm(duck.id);
            onClose();
        } catch (err) {
            if (err.response?.status === 404) {
                setError('This duck is no longer available.');
            } else {
                setError(err.response?.data?.message || 'Unable to delete duck.');
            }
        } finally {
            setDeleting(false);
        }
    };

    return (
        <Dialog open onClose={deleting ? undefined : onClose}
            fullWidth maxWidth="xs" aria-labelledby="delete-dialog-title">

            <DialogTitle id="delete-dialog-title" sx={{ fontWeight: 700 }}>
                <Stack direction="row" alignItems="center" sx={{ gap: 1.5 }}>
                    <DeleteOutlineIcon color="error" />
                    Delete Duck?
                </Stack>
            </DialogTitle>

            <DialogContent dividers>
                <Stack spacing={2}>

                    {error && <Alert severity="error">{error}</Alert>}

                    <Typography>
                        Are you sure you want to remove this duck from the warehouse inventory?
                    </Typography>

                    <Box sx={{ backgroundColor: 'background.default', p: 2, borderRadius: 2 }}>
                        <Typography>Color: {duck.color}</Typography>
                        <Typography>Size: {duck.size}</Typography>
                        <Typography>Unit Price: ${Number(duck.price).toFixed(2)}</Typography>
                        <Typography>Quantity: {duck.quantity.toLocaleString('en-US')}</Typography>
                    </Box>

                    <Typography variant="body2" color="text.secondary">
                        This record will no longer appear in the active inventory.
                    </Typography>

                </Stack>
            </DialogContent>

            <DialogActions sx={{ p: 2 }}>
                <Button onClick={onClose} disabled={deleting} autoFocus>
                    Cancel
                </Button>

                <Button variant="contained" color="error"
                    onClick={handleDelete} disabled={deleting}>
                    {deleting ? 'Deleting...' : 'Delete Duck'}
                </Button>
            </DialogActions>
        </Dialog>
    );
}